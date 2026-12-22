package tasks.daxuanwo

import MainData
import data.Config
import data.HeroBean
import data.MPoint
import data.MRect
import getImage
import getImageFromRes
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import log
import opencv.hasImage
import tasks.Boss
import tasks.SimpleHeZuoHeroDoing
import tasks.XueLiang
import tasks.daxuanwo.utils.WX59
import tasks.daxuanwo.utils.WX79
import tasks.daxuanwo.utils.WX89
import ui.zhandou.UIKeyListenerManager
import utils.ImgUtil
import utils.ImgUtil.slidingPixelMatch
import utils.MRobot
import java.awt.event.KeyEvent
import java.io.File

// 9  29 都自动执行
abstract class BaseSimpleXWHeroDoing() : SimpleHeZuoHeroDoing(), UIKeyListenerManager.UIKeyListener {

    var heroDown49: HeroBean? = null
    var midHeros69: List<HeroBean>? = null

    var auto29 = true
    var auto49 = false
    var auto59 = true
    var auto79 = true
    var auto89 = true

    override suspend fun onKeyDown(code: Int): Boolean {
        //如果龙王识别出错可以按快捷下对应卡牌，但不知道快捷键按下得时间，所以不能延时进行上卡，只能快捷键9来恢复上卡

        if (code == KeyEvent.VK_NUMPAD9) {//9强制改变waitting，防止waiting有逻辑错误不上卡
            waiting = !waiting
            return true
        }

        if (code == KeyEvent.VK_NUMPAD0) {
            if (curGuan == 9) {
                GlobalScope.launch {
                    MRobot.moveFullScreen()
                }
                return true
            }
            if (curGuan == 49) {
                g49 = 1
                return true
            }
            if (curGuan == 69) {
                g69State += 1
                if (g69State >= 2) {
                    g69State = 0
                }
                return true
            }
            if (curGuan == 79) {
                //点击结束自动旋转
                WX79.doing = false
            }
            if (curGuan == 89) {
                //点击结束自动旋转
                WX89.doing = false
            }

        }
        if (code == KeyEvent.VK_NUMPAD3) {
            if (curGuan == 49) {
                g49 = 2
                return true
            }
        }
        return false


    }


    fun add50(fullsHeros: List<HeroBean>, midHeros: List<HeroBean>, onlySetMid: Boolean = false) {
        midHeros69 = midHeros
        if (onlySetMid) return
        //这里要晚一点
        addGuanDeal(52) {
            over {
                fulls(*fullsHeros.toTypedArray())
            }
            chooseHero {
                val otherHeros = fullsHeros.filter { !midHeros.contains(it) }
                if (!carDoing.carps.get(0).hasHero() || !carDoing.carps.get(1).hasHero()) {
                    //如果01位置空着，就上其他的
                    upAny(*otherHeros.toTypedArray())
                } else if (!carDoing.carps.get(2).hasHero() || !carDoing.carps.get(3).hasHero()) {
                    //如果01都上好后，2，3有空的，则上mids
                    var index = upAny(*midHeros.toTypedArray())
                    if (index > -1) {
                        index
                    } else {
                        //如果没有mids预选，可以上 0，1位置的英雄
                        val list = carDoing.carps.take(2).map {
                            it.mHeroBean!!
                        }
                        upAny(*list.toTypedArray())
                    }
                } else {
                    //如果0123都不空了，就开始全部上满
                    upAny(*fullsHeros.toTypedArray())
                }
            }

            onStart {

                //如果不在fulls里，就下掉
                carDoing.carps.forEach {
                    if (it.mHeroBean != null && !fullsHeros.contains(it.mHeroBean)) {
                        carDoing.downHero(it.mHeroBean!!)
                    }
                }

                //如果要摆中间的两个 不在中间，就下掉要重上
                midHeros.forEach {
                    if (it.position != 2 && it.position != 3) {
                        carDoing.downHero(it)
                    }
                }

                //看中间的两个是不是要摆放的，不是的话，要下掉
                var hero2 = carDoing.carps.get(2).mHeroBean
                if (hero2 != null && !midHeros.contains(hero2)) {
                    carDoing.downPosition(2)
                }
                hero2 = carDoing.carps.get(3).mHeroBean
                if (hero2 != null && !midHeros.contains(hero2)) {
                    carDoing.downPosition(3)
                }


            }

        }
    }

    var g49 = 0
    open fun add49(heroBean: HeroBean) {
        heroDown49 = heroBean

        addGuanDeal(48) {
            over {
                heroDown49!!.isInCar()
            }
            chooseHero {
                upAny(heroDown49!!)
            }
            onStart {
                carDoing.downHero(heroDown49!!)
            }
        }

        addGuanDeal(49) {
            over {
                curGuan > 49 || (g49 == 2 && heroDown49!!.isFull() && g49StartBoss == null)
            }
            chooseHero {
                if (heroDown49!!.isFull() && g49StartBoss != null) {
                    g49 = 3
                }

                if (g49 == 3) {
                    g49StartBoss?.invoke(this) ?: -1
                } else {

                    val index = indexOf(heroDown49)
                    if (index > -1) {
                        while (g49 == 0) {
                            delay(100)
                        }
                        if (g49 != 2) {
                            carDoing.downHero(heroDown49!!)
                            g49 = 0
                            delay(100)
                        }
                        index
                    } else {
                        -1
                    }
                }
            }
            onStart {
                start49Listener()
            }
            des = "需要切的时候按0，会自动下卡再上卡，收集完成后按3，切换的卡会上满"
        }
    }

    var lastQiu49 = 0L
    lateinit var qiu49: HeroBean
    var qiu49Time: Long = 0L

    /**
     * 其实这里也就小号用的到，这个球基本也就是魔球了
     */
    fun add49WithQiu(heroBean: HeroBean, qiu: HeroBean, qiuTime: Long) {
        heroDown49 = heroBean
        qiu49 = qiu
        qiu49Time = qiuTime

        addGuanDeal(48) {
            over {
                heroDown49!!.isInCar()
            }
            chooseHero {
                upAny(heroDown49!!)
            }
            onStart {
                carDoing.downHero(heroDown49!!)
            }
        }

        addGuanDeal(49) {
            over {
                curGuan > 49
            }
            chooseHero {
                if (heroDown49!!.isFull()) {
                    g49 = 3
                }

                if (g49 == 3) {//兼顾打磨 打魂
                    var mo = indexOf(qiu49)
                    if (System.currentTimeMillis() - lastQiu49 > qiu49Time - 1000 && mo > -1) {
                        lastQiu49 = System.currentTimeMillis()
                        return@chooseHero mo
                    } else {
                        if (g49StartBoss != null) {
                            return@chooseHero g49StartBoss?.invoke(this) ?: -1
                        } else {
                            if (mo > -1) {
                                delay(qiu49Time - 1000 - (System.currentTimeMillis() - lastQiu49))
                                lastQiu49 = System.currentTimeMillis()
                                return@chooseHero mo
                            } else {
                                return@chooseHero -1
                            }
                        }
                    }
                } else if (g49 == 2) {//打完融合，boss和满herodown的两个阶段都不再需要打魔球了，鱼人战将基本都够攻速了，打魔没效果了。
                    return@chooseHero upAny(heroDown49!!)
                } else {
                    var mo = indexOf(qiu49)
                    val index = indexOf(heroDown49)
                    //融合阶段
                    if (g49 == 1) {
                        carDoing.downHero(heroDown49!!)
                        g49 = 0
                    }

                    if (!heroDown49!!.isInCar()) {
                        //没在车上就赶紧上车，通常就是刚下了卡，那就赶紧上去，先不考虑球，如果预选里没有，再看是否扔魔不扔就反-1刷新了
                        if (index > -1) {
                            return@chooseHero index
                        } else if (mo > -1 && XueLiang.getXueLiang() > 0.9f) {//这里不管时间也没关系，只有血量够就可以扔魔
                            lastQiu49 = System.currentTimeMillis()
                            return@chooseHero mo
                        } else {
                            return@chooseHero -1 //没魔就放弃这次， 去刷新上卡
                        }
                    }
                    if (mo > -1) {
                        //如果在车上，这里就可以等，但等的逻辑里必须判断g49==1让下卡的情况
                        while (System.currentTimeMillis() - lastQiu49 < qiu49Time && g49 == 0) {
                            delay(100)
                        }
                        if (g49 == 1) {
                            carDoing.downHero(heroDown49!!)
                            g49 = 0
                        }
                        if (!heroDown49!!.isInCar() && index > -1) {
                            return@chooseHero index
                        } else {
                            lastQiu49 = System.currentTimeMillis()
                            return@chooseHero mo
                        }
                    }


                    //如果上面都没走，证明没特殊情况，所以至少也要刷出魔球来，这里就返回-1去刷出魔球了需要
                    return@chooseHero -1
                }
            }
            onStart {
                start49Listener()
            }
            des = "需要切的时候按0，会自动下卡再上卡，收集完成后按3，切换的卡会上满"
        }
    }

    var g49StartBoss: (suspend (List<HeroBean?>) -> Int)? = null

    /**
     * 69的额外操作，比如打魔，打魂，在特定生命周期扔给外面，Int, 0代表下卡前，1代表上卡中，2代表上满后
     * 如果因为没有预选卡 就返回-2
     */
    var g69StartBoss: (suspend (List<HeroBean?>, Int) -> Int)? = null

    var g69State = 0 //0:全上，1 下中间俩
    var g69Type = 1  // 0：正常上，按顺序，有哪个上哪个，
    // 1：没都上车时，优先上没上车的。比如要满鱼人，但也要上个电法撑速度，
    // 当有鱼人电法时如果电法没在车，就先电法，后面就都一样了
    //

    // 不管g69Type是什么，在达到g69基本要求后，是否需要第一个优先快速满，与upany的区别就是如果没第一个有第二个但也有光球时，upany会优先上卡
    //而不是上光（光还验卡呢）。这里优先用光来撞运气去满第一个，然后考虑节省掉验光操作
    var g69TypeFirstQuickFull = true

    var g69guangCount = 0
    var g69allNeedStar = 8
    override suspend fun onGuangqiuPost() {
        if (curGuan == 69) {
            var noFullCount = carDoing.carps.count {
                !(it.mHeroBean?.isFull() ?: true)
            }
            if (noFullCount == 1) {//只有一个英雄就直接长星，15光了
                carDoing.carps.find {
                    !(it.mHeroBean?.isFull() ?: true)
                }?.apply {
                    addHero()
//                if(mHeroBean?.isFull() == true){
//                    mHeroBean?.checkStarLevelUseCard(carDoing)
//                }
                }
            } else if (noFullCount < 1) {//都满着就不用验了
                return
            } else {
                g69guangCount++
            }
            return
        }
        super.onGuangqiuPost()
    }

    fun add69(fixeMidHeros: List<HeroBean>? = null, hunqiu: HeroBean? = null, auto: Boolean = false) {
        if (fixeMidHeros != null) {//这种是为了 类似天使这种只能68，69再上，防止抢兵的，中间先上别的，68的时候再修正成天使

            addGuanDealWithHerosFull(68, fixeMidHeros, midHeros69?.filter {
                !fixeMidHeros.contains(it)
            })
            midHeros69 = fixeMidHeros

        }
        addGuanDeal(69) {
            over {
                curGuan > 69
            }

            chooseHero {
                if (g69State == 0) {
                    if (midHeros69?.all { it.isFull() } == true) {
                        while (g69State == 0 && curGuan < 70) {
                            delay(200)
                            val outIndex = g69StartBoss?.invoke(this, 2) ?: -1
                            if (outIndex > -1) {
                                return@chooseHero outIndex
                            }
                        }
                    } else {

                        val outIndex = g69StartBoss?.invoke(this, 1) ?: -1
                        if (outIndex > -1) {
                            return@chooseHero outIndex
                        }

                        var index = -1
                        //type = 0
                        if (g69Type == 0) {
                            if (g69TypeFirstQuickFull) {
                                //优先快速满第一个,这里就包含光了
                                index = upAny(midHeros69!!.first())
                            }

                            if (index < 0) {
                                index = upAny(*midHeros69!!.toTypedArray())
                            }

                        } else if (g69Type == 1) {
                            if (hunqiu != null) {
                                val hun = indexOf(hunqiu)
                                if (hun > -1 && XueLiang.getXueLiang() < 0.95) {
                                    return@chooseHero hun
                                }
                            }
                            //第一个都没上车。都走正常顺序
                            if (!midHeros69!!.first().isInCar()) {
                                index = upAny(*midHeros69!!.toTypedArray())
                            } else if (!midHeros69!!.get(1).isInCar()) {
                                //第二个没上车，优先上车
                                index = upAny(*midHeros69!!.reversed().toTypedArray())
                            } else {

                                if (g69TypeFirstQuickFull) {
                                    //优先快速满第一个,这里就包含光了
                                    index = upAny(midHeros69!!.first())
                                }

                                if (index < 0) {
                                    index = upAny(*midHeros69!!.toTypedArray())
                                }
                            }
                        }

                        if (index > -1) {
                            if (midHeros69!!.sumOf { it.currentLevel } + g69guangCount >= g69allNeedStar - 1) {
                                midHeros69!!.forEach {
                                    it.setFull()//当前星 + 光 = 满-1 就都设置为满就可以了.(因为index还没返回出去，所以按-1计算
                                }
                            }
                        }

                        return@chooseHero index
                    }
                }
                if (g69State == 1) {
                    val outIndex = g69StartBoss?.invoke(this, 0) ?: -1
                    if (outIndex == -2) {
                        return@chooseHero -1
                    } else if (outIndex > -1) {
                        return@chooseHero outIndex
                    }
                    //如果不是因为没有预选卡，且返回-1，代表外面不处理了，再下卡

                    midHeros69?.forEach {
                        carDoing.downHero(it)
                    }
                    g69guangCount = 0
                    //备卡第一个
                    val ind = upAny(midHeros69!!.first())

                    if (ind > -1) {
//                        while (g69State == 1) {
//                            delay(50)
//                        }

                        XueLiang.observerXueDown(0.4f) {
                            g69State != 1 || curGuan > 69
                        }
                        delay(1000)
                        g69State = 0

                        return@chooseHero ind
                    }
                }
                -1
            }

            onStart {
                g69allNeedStar = midHeros69!!.sumOf {
                    it.fullStarNum
                }
//                if(auto) {
                start69Listener(auto)
//                }
            }

            des = "69关，按0依次执行 下中间两个或上满中间两个"
        }
    }

    private fun start69Listener(auto: Boolean) {

        val checkRect = MRect.createWH(78, 326, 205, 55)
        val platImg = getImageFromRes("${Config.platName}/tezheng/xuanwo/wx69.png")
        GlobalScope.launch {
            while (curGuan == 69 && running) {
                val img = getImage(checkRect)
                MainData.curGuanKaDes.value = "69关，正在检测标记"
                log(MainData.curGuanKaDes.value, true)

                if (img.hasImage(platImg, true)) {
                    MainData.curGuanKaDes.value = "检测到标记，4秒后下卡"
                    App.save()
                    log(MainData.curGuanKaDes.value)
                    delay(3000)
                    if (auto) {
                        g69State = 1
                    }
                    MainData.curGuanKaDes.value = "发出下卡指令，10秒后再检测"
                    log(MainData.curGuanKaDes.value, true)
                    delay(10000)//等10秒再验，可能不止10秒，得普攻4下左右吧
                }
                delay(200)
            }
        }
    }


    override fun onGuanChange(guan: Int) {
        super.onGuanChange(guan)

        try {//autoDo的都catch一下，异常不影响主流程


            if (guan == 9) {
                GlobalScope.launch {
                    delay(1000)
                    MRobot.moveFullScreen()
                }
            }
            if (guan == 29 && auto29) {
                start29()
            } else {
                stop29()
            }

            if (guan == 59) {
                WX59.autoDo(auto59)
            }
            if (guan == 79 && auto79) {

                val mRects = arrayListOf<MRect>()
                mRects.addAll(carDoing.carps.map {
                    it.mRect.scale(0.3f)
                })

                //尝试帮队友点击气泡
                val otherCar = otherCarDoing.carps.map {
                    it.mRect.scale(0.3f)
                }

                mRects.addAll(otherCar)

                WX79.autoDo(mRects) {
                    curGuan > 79
                }
            }
            if (guan == 89 && auto89) {
                WX89.autoDo {
                    curGuan > 89
                }
            }

            if (guan in listOf(-1)) {
                App.startAutoSave(200)
            } else {
                App.stopAutoSave()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    override fun onGuanFix(guan: Int) {
        guankaTask?.setCurGuanIndex(guan)
    }

    override fun onLongWangZsClick() {
    }

    override fun onLongWangFsClick() {
    }

    override fun onKey3Down() {
    }

    override fun onWaitingClick() {
        waiting = !waiting
    }


    override fun onStart() {
        super.onStart()
        UIKeyListenerManager.addKeyListener(this)
    }

    override fun onStop() {
        super.onStop()
        UIKeyListenerManager.removeKeyListener(this)
        App.stopAutoSave()
    }


    var job29: Job? = null
    fun start29() {
        var subFoler = "${Config.platName}/xuanwo/"
        val daxia = getImageFromRes("${subFoler}xw_daxia.png")
        val xw_pangxie = getImageFromRes("${subFoler}xw_pangxie.png")
        val xw_shaoji = getImageFromRes("${subFoler}xw_shaoji.png")
        val xw_shaoyu = getImageFromRes("${subFoler}xw_shaoyu.png")
        val xw_zhutou = getImageFromRes("${subFoler}xw_zhutou.png")

        job29?.cancel()
        job29 = GlobalScope.launch {
            while (curGuan == 29) {
                val img = getImage(MRect.createWH(675, 210, 54, 30))
                val sim = 0.95
                val point = if (ImgUtil.isImageSim(img, daxia, sim)) {
                    MPoint(650, 300)
                } else if (ImgUtil.isImageSim(img, xw_pangxie, sim)) {
                    MPoint(410, 310)
                } else if (ImgUtil.isImageSim(img, xw_shaoji, sim)) {
                    MPoint(470, 410)
                } else if (ImgUtil.isImageSim(img, xw_shaoyu, sim)) {
                    MPoint(580, 410)
                } else if (ImgUtil.isImageSim(img, xw_zhutou, sim)) {
                    MPoint(530, 270)
                } else {
                    null
                }
                if (point != null) {
                    point.clickPc()
                    delay(5000)
                } else {
                    delay(100)
                }
            }
        }
    }

    fun stop29() {
        job29?.cancel()
    }

    fun start59() {

    }

    fun stop59() {

    }

    open fun on49Do(pos: Int, name: String) {

    }

    fun start49Listener() {
        if(!auto49)return
        GlobalScope.launch {
            delay(16000)//废话
            val targetRect = MRect.createWH(0, 320, 990, 80)
            val folder = "${Config.platName}/tezheng/xuanwo/xw49/"
            val pjv = getImageFromRes("${folder}tjn_1.png") to "jv"
            val psm = getImageFromRes("${folder}tsm_1.png") to "sm"
            val psy = getImageFromRes("${folder}thy_1.png") to "sy"
            val pzhu = getImageFromRes("${folder}tzhu_1.png") to "zhu"

            val plats = listOf(pjv, psm, psy, pzhu)
            var jvsmCount = 0
            var smRead = false
            var jvRead = false
            while (curGuan == 49 && g49 < 2) {
                delay(100)
                val img = getImage(targetRect)
                log("开始检测49一个图")
                plats.forEach { plat ->


                    val pair = slidingPixelMatch(plat.first, img)
                    log(" ${pair.first} 位置${pair.second?.x} 名字;${plat.second}")
                    //左380，右683 日志。自己留点操作空间，左390，右675
                    if (pair.first > 0.15) {
                        log("when 0.15 rate: ${pair.first} 位置${pair.second?.x} 名字;${plat.second}")

                        if (plat == psm || plat == pjv) {
                            //防止delay后，还识别到萨满娇女的
                            if (plat == psm && smRead) {
                            } else if (plat == pjv && jvRead) {

                            } else {
                                if (plat == psm) {
                                    smRead = true
                                }
                                if (plat == pjv) {
                                    jvRead = true
                                }

                                jvsmCount++
                                if (carDoing.chePosition == 0) {//左车立马下
                                    g49 = 1
                                } else {//右 不动
                                }
                                if (jvsmCount < 2) {
                                    delay(14000)
                                } else {
                                    delay(5000)//这里要等一下，否则上面刚=1，这里立马=2
                                    g49 = 2//出两个萨满了，就可以满卡了
                                }
                            }
                        } else {
                            //海妖和猪
                            val x = pair.second?.x?:-1
                            MainData.curGuanKaDes.value = "识别到${plat.second} 位置 X：${pair.second?.x}"
                            if(x>0){

                                if(x<410 && carDoing.chePosition == 0){
                                    g49 = 1
                                    delay(3000)
                                }
                                if(x>660 && carDoing.chePosition !=0){
                                    g49 = 1
                                    delay(3000)
                                }

                            }

//                            if (carDoing.chePosition == 0) {
//                                delay(2800)
//                                g49 = 1
//                                delay(10500)//这里早点
//                                g49 = 1
//                                delay(1000)
//                            } else {
//                                delay(8500)
//                                g49 = 1
//                                delay(5500)
//                            }
                        }

                    }

                }
            }
        }

    }
}