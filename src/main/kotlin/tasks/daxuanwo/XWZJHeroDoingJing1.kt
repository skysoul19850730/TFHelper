package tasks.daxuanwo

import data.HeroBean
import data.HeroCreator
import java.awt.event.KeyEvent

class XWZJHeroDoingJing1 : BaseSimpleXWHeroDoing() {
    val yanmo = HeroCreator.yanmo.create()
    val bingniao = HeroCreator.bingniao.create()
    val tianshi = HeroCreator.tianshi.create()
    val xiaoye = HeroCreator.xiaoye.create()
    val feiting = HeroCreator.feiting.create()
    val moqiu = HeroCreator.moqiu.create()
    val sishen = HeroCreator.sishen.create()

    val huanqiu = HeroCreator.huanqiu.create()
    val gugu = HeroCreator.gugu.create()
    val guangqiu = HeroCreator.guangqiu.create()


    override fun initHeroes() {
        super.initHeroes()
        auto59 = true
//        auto79 = true
        heros = arrayListOf(
            sishen, bingniao, huanqiu, moqiu, yanmo, gugu, feiting, tianshi, guangqiu, xiaoye
        )
        addGuanDeal(0) {
            over {
                fulls(tianshi, gugu, bingniao, sishen, yanmo, xiaoye, feiting)
            }
            chooseHero {
                val list4 = listOf(bingniao, gugu, sishen, xiaoye)
                val listNotIn = list4.filter { it.position < 0 }
                val listIn = list4.filter { it.position>=0 }
                if (carDoing.openCount() > 4) {

                    //优先上没上的
                    upAny(arrayListOf<HeroBean>().apply {
                        add(feiting)
                        addAll(listNotIn)
                        addAll(listIn)
                    })
                } else if (carDoing.openCount() > 2) {
                    upAny(arrayListOf<HeroBean>().apply {
                        add(feiting)
                        add(tianshi)
                        add(yanmo)
                        addAll(listIn)
                    })
                } else{
                    upAny(tianshi,bingniao,gugu,xiaoye,sishen,yanmo,feiting)
                }
            }
        }

        changeZhuangbei(21,{yandou})

//        addGuanDeal(31){
//            over { yanmo.isInCar() && yanmo.currentLevel<3 }
//            chooseHero {
//                upAny(yanmo)
//            }
//            onStart {
//                carDoing.downHero(yanmo)
//            }
//        }

        add49WithQiu(yanmo,moqiu,5000L)

        //内部实际是52关开始
//        add50(listOf(huanqiu, yanmo, feiting, bingniao, sishen, xiaoye, tianshi), listOf(bingniao, tianshi))

        changeZhuangbei(51,{longxin})

//        add69()
//        g69State = 1//跟波打，上来就是1  下卡，等掉血上去抗个无敌就可以了，就不需要快捷键上下卡了

//        addGuanDealWithHerosFull(70, listOf(gugu), listOf(yanmo))

//        addGuanDealWithHerosFull(82, listOf(yanmo), listOf(gugu))

        addGuanDeal(80){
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