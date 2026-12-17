package tasks.huodong.fengyun

import App
import data.HeroBean
import kotlinx.coroutines.delay
import log
import tasks.SimpleHeZuoHeroDoing

open class BaseFengYun : SimpleHeZuoHeroDoing() {


    lateinit var upHeros: List<HeroBean>

    var state = 0

    val autoCaiji = false

    override fun initHeroes() {
        addGuanDeal(0) {
            over { fulls(*upHeros.toTypedArray())}
            chooseHero {
                upAny(upHeros)
            }
        }

        curGuanDeal = guanDealList[0]
    }

    override fun onStart() {
        super.onStart()
        if (autoCaiji) {
            App.startAutoSave()
        }
    }

    override fun onStop() {
        super.onStop()
        if (autoCaiji) {
            App.stopAutoSave()
        }
    }

}