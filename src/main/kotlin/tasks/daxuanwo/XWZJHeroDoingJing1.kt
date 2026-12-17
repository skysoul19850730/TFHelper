package tasks.daxuanwo

import data.HeroBean
import data.HeroCreator
import kotlinx.coroutines.delay
import java.awt.event.KeyEvent

class XWZJHeroDoingJing1 : BaseSimpleXWHeroDoing() {
    val xuemo = HeroCreator.xuemo.create()
    val zhanjiang = HeroCreator.zhanjiang.create()
    val tianshi = HeroCreator.tianshi.create()
    val xiaoye = HeroCreator.xiaoye.create()
    val feiting = HeroCreator.feiting.create()
    val jiaonv = HeroCreator.jiaonv.create()
    val dianfa = HeroCreator.dianfa.create()

    val hunqiu = HeroCreator.hunqiu.create()
    val sishen = HeroCreator.sishen.create()

    val haiyao = HeroCreator.haiyao.create()

    var lastHun = 0L

    private suspend fun backHun(index: Int): Int {
        if (index > -1) {
            if (System.currentTimeMillis() - lastHun > 2000) {
                lastHun = System.currentTimeMillis()
                return index
            } else {
                delay(2000 - (System.currentTimeMillis() - lastHun))
                lastHun = System.currentTimeMillis()
                return index
            }
        }
        return index
    }
    override fun initHeroes() {
        super.initHeroes()
        auto59 = true
        g49StartBoss = {
            var index = it.indexOf(hunqiu)
            backHun(index)
        }
//        auto79 = true
        heros = arrayListOf(
            sishen, zhanjiang, dianfa, hunqiu, xuemo, jiaonv, feiting, tianshi, haiyao, xiaoye
        )
        addGuanDeal(0) {
            over {
                fulls(tianshi, jiaonv, zhanjiang, dianfa, xuemo, xiaoye, feiting)
            }
            chooseHero {
                val list = arrayListOf(xuemo,tianshi, zhanjiang, jiaonv, xiaoye, dianfa)
                if(feiting.isInCar()){
                    list.add(feiting)
                }else{
                    list.add(0,feiting)
                }
                upAny(*list.toTypedArray())
            }
        }

        addGuanDealWithHerosFull(46, listOf(haiyao), listOf(tianshi))

//        add49WithQiu(feiting, hunqiu, 2500L)
        add49(feiting)

        //内部实际是52关开始
//        add50(listOf(dianfa, xuemo, feiting, zhanjiang, sishen, xiaoye, tianshi), listOf(zhanjiang, tianshi))

//        changeZhuangbei(51,{longxin})
        addGuanDealWithHerosFull(51, listOf(tianshi), listOf(haiyao))
//        add69()
//        g69State = 1//跟波打，上来就是1  下卡，等掉血上去抗个无敌就可以了，就不需要快捷键上下卡了

//        addGuanDealWithHerosFull(70, listOf(jiaonv), listOf(xuemo))

//        addGuanDealWithHerosFull(82, listOf(xuemo), listOf(jiaonv))

//        addGuanDeal(77) {
//            over { sishen.isInCar() }
//            chooseHero { upAny(sishen) }
//            onStart {
//                carDoing.downHero(tianshi)
//            }
//        }
        gudingShuaQiuTask("hunqiu",69,1600, overGuan = 70)
        addGuanDealWithHerosFull(75, listOf(sishen), listOf(tianshi))

        gudingShuaQiuTask("hunqiu",78,1600, overGuan = 80)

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

        if (code == KeyEvent.VK_NUMPAD0) {
            if (curGuan == 49) {
                g49 = 1
                return true
            }
        }

        return super.onKeyDown(code)
    }
}