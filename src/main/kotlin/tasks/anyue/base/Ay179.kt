package tasks.anyue.base

import CardDigitRecognizer4Anyue179
import data.Config
import data.HeroBean
import getImage
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import log
import tasks.SimpleHeZuoHeroDoing
import utils.AYUtil

class Ay179(val heroDoing: BaseAnYueHeroDoing) : AnSub {

    var curPuke = 0
    override fun addToHeroDoing() {
        addToHeroDoingUseBing()
    }

    var lastBing = 0L
    var timePreBing = 2800L
    var paiOver = false
    suspend fun daBing() {
        if (System.currentTimeMillis() - lastBing > timePreBing) {

        } else {
            delay(timePreBing - (System.currentTimeMillis() - lastBing))
        }
        lastBing = System.currentTimeMillis()
    }

    private fun addToHeroDoingUseBing() {
        heroDoing.apply {
            val bingqiu = heros.firstOrNull { it.heroName == "bingqiu" }
            addGuanDeal(179) {
//                over { curGuan > 179 }
//                chooseHero {
//                    if (curPuke > 0 && needPuke()) {//需要扑克，要让扑克撞上，不需要的打死
//                        delay(6000 - (System.currentTimeMillis() - shibieTime))
//                        indexOf(bingqiu)
//                    } else {
//                        daBing()
//                        if (curPuke > 0 && needPuke()) {//要的就等6秒
//                            delay(6000 - (System.currentTimeMillis() - shibieTime))
//                        }
//                        indexOf(bingqiu)
//                    }
//
//
//                }
//                onStart {
//                    shibiePai()
//                }
                onlyDo {
                    shibiePai()
                }
            }
        }
    }

    var shibieTime = 0L

    fun shibiePai() {
        shibieTime = System.currentTimeMillis()
        GlobalScope.launch {
            shibieTime += 12000
            while (heroDoing.curGuan == 179 && heroDoing.running) {
                shibieTime+=8000
                delay(shibieTime-System.currentTimeMillis()-500)
                val res = doOcrOne()
                if(res>0){
                    curPuke = res
                }
            }
        }
    }

    suspend fun doOcrOne(): Int {
        val result: Int = withTimeoutOrNull<Int?>(3000) {
            while (heroDoing.curGuan == 179 && heroDoing.running) {
                val img = getImage()
                val ocr = CardDigitRecognizer4Anyue179.recognize(img)
                if (ocr.isNullOrEmpty()) {

                } else {
                    var curPuke = when (ocr) {
                        "A" -> 1
                        "2" -> 2
                        "3" -> 3
                        "4" -> 4
                        "5" -> 5
                        "6" -> 6
                        "7" -> 7
                        "8" -> 8
                        "9" -> 9
                        "10" -> 10
                        "J" -> 11
                        "Q" -> 12
                        "K" -> 13
                        "JOKER" -> 20
                        else -> -1
                    }
                    if (curPuke > 0) {
                        log("ocr one : ${curPuke}")
                        return@withTimeoutOrNull curPuke
                    }
                }
                delay(100)
            }
            return@withTimeoutOrNull -1
        } ?: return -1
        return result
    }

    var pukes = arrayListOf<Int>()
    //    fun paiXueZai() = Config.AyPukeXuePoint.isFit()
    fun needPuke(): Boolean {
        if(curPuke<=0)return false
        if (curPuke == 20) {
            pukes.add(curPuke)
            return true
        } else {
            var min = pukes.filter { it < 20 }.minOrNull()
            var max = pukes.filter { it < 20 }.maxOrNull()

            if (min == null || max == null) {//min为空就代码没 普通牌了
                pukes.add(curPuke)
                return true
            }

            if (!pukes.contains(curPuke)
                && ((curPuke > min && curPuke - min < 5) || (curPuke < max && max - curPuke < 5))
            ) {
                pukes.add(curPuke)
                return true
            }
        }
        return false
    }
}