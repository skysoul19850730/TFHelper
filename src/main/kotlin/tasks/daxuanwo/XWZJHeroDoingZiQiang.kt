package tasks.daxuanwo

import data.HeroCreator
import kotlinx.coroutines.delay
import java.awt.event.KeyEvent

class XWZJHeroDoingZiQiang : BaseSimpleXWHeroDoing() {
    val xiaoye = HeroCreator.xiaoye.create()
    val zhanjiang = HeroCreator.zhanjiang.create()
    val xuemo = HeroCreator.xuemo.create()
    val feiting = HeroCreator.feiting.create()
    val gugu = HeroCreator.gugu.create()

    val hunqiu = HeroCreator.hunqiu.create()
    val haiyao = HeroCreator.haiyao.create()

    val tieqi = HeroCreator.tieqi.create()
    val guangqiu = HeroCreator.guangqiu.create()
    val sishen = HeroCreator.sishen.create()

    var lastHun = 0L

    private suspend fun backHun(index: Int,time:Long = 2000): Int {
        if (index > -1) {
            if (System.currentTimeMillis() - lastHun > time) {
                lastHun = System.currentTimeMillis()
                return index
            } else {
                delay(time - (System.currentTimeMillis() - lastHun))
                lastHun = System.currentTimeMillis()
                return index
            }
        }
        return index
    }
    override fun initHeroes() {
        midHeros69 = listOf(tieqi,zhanjiang)
        super.initHeroes()
        auto49 = true
        auto59 = true
//        g49StartBoss = {
//            var index = it.indexOf(hunqiu)
//            backHun(index)
//        }
        g69StartBoss = {it,step->
            var index = it.indexOf(hunqiu)
            if(index<0){
                 -2
            } else if (System.currentTimeMillis() - lastHun > if(step==1) 4000 else 5000) {
                lastHun = System.currentTimeMillis()
                index
            } else {
                -1
            }
        }
        heros = arrayListOf(xiaoye, zhanjiang, xuemo, feiting, gugu, hunqiu, haiyao, tieqi, guangqiu, sishen)
        addGuanDeal(0) {
            over {
                fulls(zhanjiang, gugu, feiting, xiaoye, xuemo, haiyao, tieqi)
            }
            chooseHero {
                val list= listOf(feiting,xuemo,xiaoye,gugu,haiyao)
                val listIn = list.filter { it.isInCar() }
                if(carDoing.openCount()<2){
                    upAny(list)
                }else if(carDoing.openCount()<4){
                    upAny(feiting,zhanjiang,tieqi,*listIn.toTypedArray())
                }else{
                    upAny(zhanjiang,xuemo,xiaoye,gugu,haiyao,tieqi,feiting)
                }
            }
        }



        add49WithQiu(feiting,hunqiu,4000)

//        add50(listOf(zhanjiang,feiting,xiaoye,hunqiu,gugu,xuemo,sishen), listOf(sishen,xuemo))
//        add69(auto = true)
        addGuanDealWithHerosFull(51, listOf(feiting,sishen), listOf(haiyao))
        add69(hunqiu = hunqiu)

        gudingShuaQiuTask("hunqiu",78,2500, overGuan = 80)

        addGuanDeal(80) {
            onlyDo {
                carDoing.carps.forEach {
                    it.downHero()
                }
            }
        }
        curGuanDeal = guanDealList.get(0)
    }

    override suspend fun onKeyDown(code: Int): Boolean {

        return super.onKeyDown(code)
    }
}