import com.benjaminwan.ocrlibrary.OcrResult
import data.MRect
import io.github.mymonstercat.Model
import io.github.mymonstercat.ocr.InferenceEngine
import io.github.mymonstercat.ocr.config.ParamConfig
import org.opencv.core.*
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import java.awt.image.BufferedImage
import java.awt.image.DataBufferByte
import java.io.File
import kotlin.math.*

object CardDigitRecognizer4Anyue179 {

    private val engine: InferenceEngine = InferenceEngine.getInstance(Model.ONNX_PPOCR_V4)
    val debug = false
    val bigRect = Rect(670, 277, 234, 167)
    var mTag = System.currentTimeMillis()
    fun snap(name: String, m: Mat) {
        if(!debug)return
        Imgcodecs.imwrite("C:\\Users\\sqc\\Desktop\\aaaa\\${mTag}\\$name", m)
    }
    /**
     * @param image   整张截图
     * @param bigRect 扑克牌所在的大 rect
     * @return 识别到的角标字符，识别不到返回 null
     */
    fun recognize(image: BufferedImage): String? {
        mTag = System.currentTimeMillis()
        val screen: Mat = toMat(image)
        val roi: Mat = Mat(screen, bigRect)

//        File("C:\\Users\\sqc\\Desktop\\aaaa").mkdirs()

        snap("0_roi.png", roi)

        val mask: Mat = extractWhiteMask(roi)
        snap("1_mask.png", mask)

        val est: CardEstimate = estimateCardRect(mask) ?: return null
        snap("2_est_box.png", drawEstBox(roi, est))

        val warped: Warped = warpWithMargin(roi, mask, est) ?: return null
        snap("3_warp_color.png", warped.color)
        snap("3_warp_white.png", warped.white)
        println( "warped=${warped.color.cols()}x${warped.color.rows()} margin=${warped.margin}")

//        // 5) 最大白轮廓外接矩形框牌（闭运算填洞，不用投影阈值）
//        val r0: Rect = locateCardByContour(warped.white) ?: return null
//        println( "cardRect x=${r0.x} y=${r0.y} w=${r0.width} h=${r0.height}")
//
//        val left: Int = r0.x + 2
//        val top: Int = r0.y + 2
//        val right: Int = r0.x + r0.width - 3
//        val bottom: Int = r0.y + r0.height - 3
//        val w: Int = right - left + 1
//        val h: Int = bottom - top + 1
//        if (w < 20 || h < 20) return null
//
//        // 6) 裁出来
//        var card: Mat = Mat(warped.color, Rect(left, top, w, h))

        // 第 6 步：warp 出图时四边各留了 margin，牌面在画布中的位置是确定的。
// 不再做开运算+轮廓检测（腐蚀会吃边），也不再二次 trim。
        val m: Int = warped.margin   // 日志里的 margin=10；若你结构体字段名不同就用对应的
        val cardRect: Rect = Rect(
            m, m,
            warped.color.cols() - 2 * m,
            warped.color.rows() - 2 * m
        )
        println(
            "cardRect x=${cardRect.x} y=${cardRect.y} w=${cardRect.width} h=${cardRect.height}"
        )
        var card: Mat = warped.color.submat(cardRect)
        if (card.rows() <= card.cols()) {
            card.release()
            return null
        }


        // 7) 横版一律顺时针 90 度成竖牌
        if (card.cols() >= card.rows()) {
            val rotated: Mat = Mat()
            Core.rotate(card, rotated, Core.ROTATE_90_CLOCKWISE)
            card = rotated
        }
        if (card.rows() <= card.cols()) return null
        snap("6_card.png", card)
        println( "card=${card.cols()}x${card.rows()}")

        // 8) 正读，不成再 180 兜底
        readCard(card)?.let {
            println( "result=$it")
            return it
        }
        val upsideDown: Mat = Mat()
        Core.rotate(card, upsideDown, Core.ROTATE_180)
        snap("7_card_180.png", upsideDown)
        val r2: String? = readCard(upsideDown)
        println( "result180=$r2")
        return r2
    }
    /** 把估的矩形画在 roi 上存盘，用于确认定位对不对 */
    private fun drawEstBox(roi: Mat, est: CardEstimate): Mat {
        val vis: Mat = roi.clone()
        val p = Array(4) { Point() }
        est.rect.points(p)
        for (i: Int in 0 until 4) {
            Imgproc.line(vis, p[i], p[(i + 1) % 4], Scalar(0.0, 0.0, 255.0), 2)
        }
        return vis
    }

    /**
     * 旋正白掩膜上：大核闭运算填平黑桃/0 杆/角标黑洞，取最大外轮廓的外接矩形。
     * 不依赖“半峰值”，不会退化成一条边。
     */
    private fun locateCardByContour(white: Mat): Rect? {
        // 再开一次，切掉弹簧杆伸出牌顶的残余白条
        var k: Int = (minOf(white.cols(), white.rows()) * 0.07).toInt()
        if (k % 2 == 0) k++
        k = k.coerceIn(7, 21)
        val kernel: Mat = Imgproc.getStructuringElement(
            Imgproc.MORPH_RECT, Size(k.toDouble(), k.toDouble())
        )
        val clean: Mat = Mat()
        Imgproc.morphologyEx(white, clean, Imgproc.MORPH_OPEN, kernel)

        val contours = ArrayList<MatOfPoint>()
        Imgproc.findContours(
            clean, contours, Mat(),
            Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE
        )
        var best: MatOfPoint? = null
        var area: Double = 0.0
        for (c: MatOfPoint in contours) {
            val a: Double = Imgproc.contourArea(c)
            if (a > area) { area = a; best = c }
        }
        val target: MatOfPoint = best ?: return null
        if (area < 500.0) return null

        val rr: RotatedRect = Imgproc.minAreaRect(MatOfPoint2f(*target.toArray()))
        var ang: Double = rr.angle
        var rw: Double = rr.size.width
        var rh: Double = rr.size.height
        // OpenCV 角度临界时 width/height 互换，统一成“宽短、高长、角近 0”
        if (ang > 45.0) {
            ang -= 90.0
            val tmp: Double = rw; rw = rh; rh = tmp
        }
        println( "warpCard ang=$ang size=${rw}x${rh}")
        if (abs(ang) > 12.0) return null   // warp 没摆正，不硬裁（先让外层失败，便于发现角度问题）

        val cx: Double = rr.center.x
        val cy: Double = rr.center.y
        val x0: Int = (cx - rw / 2.0).roundToInt() + 2
        val y0: Int = (cy - rh / 2.0).roundToInt() + 2
        val x1: Int = (cx + rw / 2.0).roundToInt() - 3
        val y1: Int = (cy + rh / 2.0).roundToInt() - 3
        val r: Rect = Rect(x0, y0, x1 - x0 + 1, y1 - y0 + 1)
        return if (r.width >= 20 && r.height >= 20) r else null
    }


    /** BufferedImage 转 OpenCV Mat（统一成 3 通道 BGR） */
    private fun toMat(image: BufferedImage): Mat {
        val bgr: BufferedImage = if (image.type == BufferedImage.TYPE_3BYTE_BGR) {
            image
        } else {
            BufferedImage(image.width, image.height, BufferedImage.TYPE_3BYTE_BGR).also {
                it.createGraphics().drawImage(image, 0, 0, null)
            }
        }
        val mat: Mat = Mat(bgr.height, bgr.width, CvType.CV_8UC3)
        val data: ByteArray = (bgr.raster.dataBuffer as DataBufferByte).data
        mat.put(0, 0, data)
        return mat
    }

    /**
     * 牌面恒定 BGR(242,242,242)：三通道都落在 230~254 的窄带内。
     * 粉色弹道、红色特效至少一个通道出界，被直接排除；
     * 再开运算切断伸出牌面的弹簧杆细条（牌面是大块，不受影响）。
     */
    private fun extractWhiteMask(bgr: Mat): Mat {
        val mask: Mat = Mat()
        Core.inRange(
            bgr,
            Scalar(230.0, 230.0, 230.0),
            Scalar(254.0, 254.0, 254.0),
            mask
        )
        val k: Mat = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(7.0, 7.0))
        Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_OPEN, k)
        return mask
    }

    /** 白色主体矩形 + 核心相对真实牌边的内缩量 */
    private data class CardEstimate(val rect: RotatedRect, val inset: Double)

    /** 透视后的结果：旋正彩图、旋正白掩膜、四边留出的边距 */
    private data class Warped(val color: Mat, val white: Mat, val margin: Int)
    /**
     * 把牌面内部的黑桃、角标等“洞”填成白色，得到覆盖整张牌的实心白区。
     * 距离变换只在实心区上做，maxDist 才对应整张牌而不是某块碎白。
     */
    private fun fillCardHoles(mask: Mat): Mat {
        var kw: Int = minOf(mask.cols(), mask.rows()) / 12
        if (kw % 2 == 0) kw++
        kw = kw.coerceIn(9, 31)
        val k: Mat = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(kw.toDouble(), kw.toDouble()))
        val closed: Mat = Mat()
        Imgproc.morphologyEx(mask, closed, Imgproc.MORPH_CLOSE, k)

        // 从四角 floodFill 外部背景；牌内被包住的洞填不到，取反即得洞
        val ff: Mat = closed.clone()
        val rows: Int = ff.rows()
        val cols: Int = ff.cols()
        val corners = listOf(
            Point(0.0, 0.0),
            Point((cols - 1).toDouble(), 0.0),
            Point(0.0, (rows - 1).toDouble()),
            Point((cols - 1).toDouble(), (rows - 1).toDouble())
        )
        for (seed: Point in corners) {
            if (ff.get(seed.y.toInt(), seed.x.toInt())[0] < 128.0) {
                val m: Mat = Mat.zeros(rows + 2, cols + 2, CvType.CV_8U)
                Imgproc.floodFill(ff, m, seed, Scalar(255.0))
            }
        }
        val holes: Mat = Mat()
        Core.bitwise_not(ff, holes)

        val solid: Mat = Mat()
        Core.bitwise_or(closed, holes, solid)
        return solid
    }

    /**
     * 距离变换：牌面中心到最近黑像素的距离大（≈牌窄边一半），
     * 0 的弹簧杆和圆环很细、距离小，按阈值化后被整块剔除；
     * 再对牌核心做凸包 + 最小外接矩形，角度不受 0 干扰。
     */
    private fun estimateCardRect(mask: Mat): CardEstimate? {
        val solid: Mat = fillCardHoles(mask)

        val contours = ArrayList<MatOfPoint>()
        Imgproc.findContours(
            solid, contours, Mat(),
            Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE
        )
        if (contours.isEmpty()) return null

        var target: MatOfPoint? = null
        var bestArea: Double = 0.0
        for (c: MatOfPoint in contours) {
            val a: Double = Imgproc.contourArea(c)
            if (a > bestArea) { bestArea = a; target = c }
        }
        val t: MatOfPoint = target ?: return null
        if (bestArea < 500.0) return null

        val hullIdx: MatOfInt = MatOfInt()
        Imgproc.convexHull(t, hullIdx)
        val srcPts = t.toArray()
        val idxList = hullIdx.toList()
        val hullPts = Array(idxList.size) { i: Int -> srcPts[idxList[i]] }

        val rr: RotatedRect = Imgproc.minAreaRect(MatOfPoint2f(*hullPts))
        println("rr size=${rr.size.width}x${rr.size.height} angle=${rr.angle}")

        val s: Double = minOf(rr.size.width, rr.size.height)
        val l: Double = maxOf(rr.size.width, rr.size.height)
        if (l <= 1.0) return null
        val ratio: Double = s / l
        if (ratio < 0.50 || ratio > 0.92) return null

        return CardEstimate(rr, 16.0)   // inset 只用于决定 warp 边距，固定值即可
    }

    /** 按主体角度旋正，四边各外扩 margin，保证真实牌边和 0 都落在图内 */
    private fun warpWithMargin(roi: Mat, mask: Mat, est: CardEstimate): Warped? {
        val pts = Array(4) { Point() }
        est.rect.points(pts)
        val q = portraitQuad(pts)


        val dbgVis: Mat = roi.clone()
        val dbgCol = arrayOf(
            Scalar(0.0, 0.0, 255.0), Scalar(0.0, 255.0, 0.0),
            Scalar(255.0, 0.0, 0.0), Scalar(0.0, 255.0, 255.0)
        )
        for (i: Int in 0 until 4) {
            Imgproc.circle(dbgVis, q[i], 6, dbgCol[i], -1)
            Imgproc.putText(dbgVis, i.toString(), q[i], Imgproc.FONT_HERSHEY_SIMPLEX, 1.5, dbgCol[i], 2)
        }


        val w0: Int = hypot(q[1].x - q[0].x, q[1].y - q[0].y).roundToInt().coerceAtLeast(1)
        val h0: Int = hypot(q[3].x - q[0].x, q[3].y - q[0].y).roundToInt().coerceAtLeast(1)
        val mg: Int = maxOf(8, (est.inset * 0.6).roundToInt())

        val W: Int = w0 + 2 * mg
        val H: Int = h0 + 2 * mg

        val map: Mat = Imgproc.getPerspectiveTransform(
            MatOfPoint2f(*q),
            MatOfPoint2f(
                Point(mg.toDouble(), mg.toDouble()),
                Point((mg + w0).toDouble(), mg.toDouble()),
                Point((mg + w0).toDouble(), (mg + h0).toDouble()),
                Point(mg.toDouble(), (mg + h0).toDouble())
            )
        )

        val color: Mat = Mat()
        Imgproc.warpPerspective(
            roi, color, map, Size(W.toDouble(), H.toDouble()),
            Imgproc.INTER_LINEAR, Core.BORDER_CONSTANT, Scalar(255.0, 255.0, 255.0)
        )

        val white: Mat = Mat()
        Imgproc.warpPerspective(
            mask, white, map, Size(W.toDouble(), H.toDouble()),
            Imgproc.INTER_NEAREST, Core.BORDER_CONSTANT, Scalar(0.0)
        )

        return Warped(color, white, mg)
    }

    /** x+y / y-x 最值法排序四点：左上、右上、右下、左下 */
    private fun orderQuad(pts: Array<Point>): Array<Point> {
        val tl: Point = pts.minByOrNull { it.x + it.y }!!
        val br: Point = pts.maxByOrNull { it.x + it.y }!!
        val tr: Point = pts.minByOrNull { it.y - it.x }!!
        val bl: Point = pts.maxByOrNull { it.y - it.x }!!
        return arrayOf(tl, tr, br, bl)
    }
    /**
     * 极角升序得顺时针绕行序；起点取 x+y 最小者（牌面左上角）。
     * 输出与源图牌面同向，不会凭空多转 180 度。
     */
    private fun portraitQuad(pts: Array<Point>): Array<Point> {
        val cx: Double = pts.map { p: Point -> p.x }.average()
        val cy: Double = pts.map { p: Point -> p.y }.average()

        val ring = pts.sortedBy { p: Point ->
            var a: Double = atan2(p.y - cy, p.x - cx)
            if (a < 0) a += 2 * PI
            a
        }.toTypedArray()

        var k: Int = 0
        for (j: Int in 1 until 4) {
            if (ring[j].x + ring[j].y < ring[k].x + ring[k].y) k = j
        }
        return arrayOf(ring[k], ring[(k + 1) % 4], ring[(k + 2) % 4], ring[(k + 3) % 4])
    }


    /**
     * horizontal=true 找顶/底边（逐行统计黑像素），false 找左/右边（逐列统计）；
     * startSide=true 对应 top/left。搜索窗口只覆盖预期牌边附近 ±margin。
     * 黑线找不到时退回白色边界，再不行退回预期位置。
     */
    private fun locateEdge(
        bin: Mat,
        white: Mat,
        horizontal: Boolean,
        startSide: Boolean,
        margin: Int
    ): Int {
        val span: Int = if (horizontal) bin.cols() else bin.rows()
        val depth: Int = if (horizontal) bin.rows() else bin.cols()
        val lo: Int = if (startSide) 0 else depth - 2 * margin
        val hi: Int = if (startSide) 2 * margin else depth

        // 1) 窄带内黑像素最多的那一行/列就是牌边（牌边横贯整边，0 的杆只占局部）
        var best: Int = -1
        var bestBlack: Int = -1
        for (i: Int in lo until hi) {
            var black: Int = 0
            for (j: Int in 0 until span) {
                val v: Double = if (horizontal) bin.get(i, j)[0] else bin.get(j, i)[0]
                if (v < 128.0) black++
            }
            if (black > bestBlack) {
                bestBlack = black
                best = i
            }
        }
        if (best >= 0 && bestBlack >= span * 0.50) return best

        // 2) 黑线断口过大：从牌面向外走，白占比第一次跌破 75% 的位置就是牌边
        val inner: Int = if (startSide) (2 * margin - 1).coerceAtMost(depth - 1)
        else (depth - 2 * margin).coerceAtLeast(0)
        val step: Int = if (startSide) -1 else 1
        var i: Int = inner
        while (i in 0 until depth) {
            var whiteCount: Int = 0
            for (j: Int in 0 until span) {
                val v: Double = if (horizontal) white.get(i, j)[0] else white.get(j, i)[0]
                if (v > 128.0) whiteCount++
            }
            if (whiteCount.toDouble() / span < 0.75) return i
            i += step
        }

        // 3) 兜底：白色主体给出的预期边
        return if (startSide) margin else depth - margin - 1
    }

    private fun readCard(card: Mat): String? {
        readJokerStrip(card)?.let { return it }
        readIndex(card)?.let { return it }
        return null
    }

    /** 左上角角标：数字 + 小花色；边距 5% 避开牌框黑线 */
    private fun readIndex(card: Mat): String? {
        val sub: Mat = cropRatio(card, 0.02, 0.01, 0.26, 0.18) ?: return null
        snap("ocr_index.png",sub)
        val raw: String = ocr(sub) ?: return null
        return raw.firstOrNull { it in "0123456789AJQK" }?.toString()
    }

    /** 王牌：左侧竖排文字 */
    private fun readJokerStrip(card: Mat): String? {
        val sub: Mat = cropRatio(card, 0.02, 0.01, 0.18, 0.45) ?: return null
        snap("ocr_joker.png",sub)
        val raw: String = (ocrJoker(sub) ?: return null).uppercase().filter { it in 'A'..'Z' }
        if (raw.length < 4) return null

        fun hit(target: String, tol: Int): Boolean {
            for (len: Int in target.length - 1..target.length + 1) {
                if (len < 3 || len > raw.length) continue
                for (i: Int in 0..raw.length - len) {
                    if (levenshtein(raw.substring(i, i + len), target) <= tol) return true
                }
            }
            return false
        }
        return if (hit("JOKER", 2) || hit("KING", 1)) "JOKER" else null
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp: IntArray = IntArray(b.length + 1) { it }
        for (i: Int in 1..a.length) {
            var prev: Int = dp[0]
            dp[0] = i
            for (j: Int in 1..b.length) {
                val t: Int = dp[j]
                val cost: Int = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                prev = t
            }
        }
        return dp[b.length]
    }


    private fun cropRatio(card: Mat, xr: Double, yr: Double, wr: Double, hr: Double): Mat? {
        val x: Int = (card.cols() * xr).toInt()
        val y: Int = (card.rows() * yr).toInt()
        val w: Int = ((card.cols() * wr).toInt()).coerceAtMost(card.cols() - x)
        val h: Int = ((card.rows() * hr).toInt()).coerceAtMost(card.rows() - y)
        if (w < 8 || h < 8) return null
        return Mat(card, Rect(x, y, w, h))
    }

    private fun ocr(roi: Mat): String? {
        val big: Mat = Mat()
        Imgproc.resize(roi, big, Size(roi.cols() * 5.0, roi.rows() * 5.0), 0.0, 0.0, Imgproc.INTER_CUBIC)
        val gray: Mat = Mat()
        if (big.channels() == 3) Imgproc.cvtColor(big, gray, Imgproc.COLOR_BGR2GRAY) else big.copyTo(gray)
        Imgproc.threshold(gray, gray, 0.0, 255.0, Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU)
        val padded: Mat = Mat()
        Core.copyMakeBorder(gray, padded, 40, 40, 40, 40, Core.BORDER_CONSTANT, Scalar(255.0))

        return try {
            val tmp: File = File.createTempFile("card_edge_", ".png")
            Imgcodecs.imwrite(tmp.absolutePath, padded)
            val cfg: ParamConfig = ParamConfig.getDefaultConfig().apply {
                maxSideLen = 1500
                boxScoreThresh = 0.3f
                boxThresh = 0.3f
                unClipRatio = 2.0f
                padding = 50
                isDoAngle = false      // 朝向由透视 + 90/180 兜底决定，禁止 OCR 翻转（防 6 变 9）
                isMostAngle = false
            }
            val r: OcrResult = engine.runOcr(tmp.absolutePath, cfg)
            tmp.delete()
            r.strRes?.trim()
        } catch (e: Exception) {
            null
        }
    }

    /** 红色竖排 JOKER 专用，不影响数字那条 isDoAngle=false 的路 */
    private fun ocrJoker(roi: Mat): String? {
        val big: Mat = Mat()
        Imgproc.resize(roi, big, Size(roi.cols() * 5.0, roi.rows() * 5.0), 0.0, 0.0, Imgproc.INTER_CUBIC)
        snap("joker_result.png",big)

        return try {
            val tmp: File = File.createTempFile("card_edge_", ".png")
            Imgcodecs.imwrite(tmp.absolutePath, big)
            val cfg: ParamConfig = ParamConfig.getDefaultConfig().apply {
                maxSideLen = 1500
                boxScoreThresh = 0.3f
                boxThresh = 0.3f
                unClipRatio = 2.0f
                padding = 50
                isDoAngle = false      // 朝向由透视 + 90/180 兜底决定，禁止 OCR 翻转（防 6 变 9）
                isMostAngle = false
            }
            val r: OcrResult = engine.runOcr(tmp.absolutePath, cfg)
            tmp.delete()
            r.strRes?.trim()
        } catch (e: Exception) {
            null
        }
    }

}
