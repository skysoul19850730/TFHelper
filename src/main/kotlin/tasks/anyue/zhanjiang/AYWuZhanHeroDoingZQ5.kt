package tasks.anyue.zhanjiang

import data.HeroBean
import data.HeroCreator
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tasks.XueLiang
import tasks.anyue.base.Ay179
import tasks.anyue.base.BaseAnYueHeroDoing

class AYWuZhanHeroDoingZQ5 : BaseAnYueHeroDoing() {

    val zhanjiang = HeroCreator.zhanjiang.create()
    val tieqi = HeroCreator.tieqi.create()
    val gugu = HeroCreator.gugu.create()
    val jiaonv = HeroCreator.jiaonv.create()
    val feiting = HeroCreator.feiting.create()
    val tuling = HeroCreator.tuling.create()
    val tianshi = HeroCreator.tianshi.create()
    val sishen = HeroCreator.sishen.create()

   
    val xuemo = HeroCreator.xuemo.create()
   

    val bingqiu = HeroCreator.bingqiu.create()


    override fun initHeroes() {
        heros = arrayListOf(zhanjiang, tieqi, tuling, tianshi, gugu, feiting, jiaonv, xuemo, bingqiu, sishen)

        addGuanDeal(0) {
            over {
                fulls(zhanjiang, gugu, jiaonv, feiting,tieqi,tianshi ,xuemo)
            }
            chooseHero {
                if (zhanjiang.isInCar()) {
                    upAny(zhanjiang, gugu, jiaonv,tieqi,tianshi, feiting,xuemo)
                } else {
                    upAny(zhanjiang,feiting)
                }
            }
        }

        add39()



        add49(false)


        add69(listOf(bingqiu))
        add79()
        add89()
        add99()

        addGuanDealWithHerosFull(101, listOf(tuling), listOf(tianshi))

        add109()

        guanDealList.add(GuanDeal(111, onlyDoSomething = {
            carDoing.downHero(feiting)
        }).apply { des = "下射线" })


        guanDealList.add(GuanDeal(120, isOver = {
            fulls(feiting)
        }, chooseHero = {
            upAny(feiting)
        }
        ))

        guanDealList.add(GuanDeal(129, isOver = { curGuan > 129 }, chooseHero = { g129Index(this) }, onGuanDealStart = {
            g129State = g129FirstState
            GlobalScope.launch {
                check129Xue()
            }
        })
            .apply { des = "按0下射线，再按0上射线，改为脚本方上下俩卡，另一方下一个就不用再操作上下卡了（可以刷魔）" })


        guanDealList.add(
            GuanDeal(
                130,
                isOver = { fulls(feiting,jiaonv) },
                chooseHero = {
                    upAny(feiting,jiaonv)
                })
        )

//        add139()
        add139(false)

        add149(feiting,gugu)

        addGuanDeal(151) {
            over { sishen.isInCar() }
            chooseHero { upAny(sishen) }
            onStart {
                carDoing.downHero(tuling)
            }
        }

        //战将会轻易打爆牌
        addGuanDealWithHerosFull(171, listOf(tianshi), listOf(zhanjiang), useGuang = false)

        //目前就只打印识别 测试，而且目前主卡不好控制伤害（用咕咕感觉小野可能没速度，会死。其他都是成长的，不能上下）
        //等冰皮，或者后面阵容有方便上下就调整伤害的，比如如果1个死神就能抗住，这里上下战将就行（没5战只有10%，上战将后，铁骑80，战将一星融的石头就35+25=60.也就是140.
        //血魔从10%打到90%。就能打爆了
        Ay179(this).addToHeroDoing()

        curGuanDeal = guanDealList.get(0)
    }

    val g129FirstState: Int //右车 1 (先下射线）  左车0（先不下）
        get() = if (chePosition == 1) 1 else 0

    var g129State = 0//0等待,1 下宝库 备宝库，2上宝库 //回到了初始态，等1再下宝库循环


    var g129XueCount = 1//0,1 下射线，2，3上射线

    suspend fun check129Xue() {

        while (curGuan <= 129) {
            XueLiang.observerXueDown(xueRate = 0.1f, over = { curGuan > 129 })
            g129XueCount++
            if (g129XueCount == 2) {
                delay(1500)
                g129XueCount = 0
                g129State = if (g129State == 0) 1 else 0
            }
            delay(2000)
        }

    }

    suspend fun g129Index(heros: List<HeroBean?>): Int {


        if (curGuan > 129) return -1

        while (g129State == 0) {
            delay(100)
            if (curGuan > 129) return -1
        }
        when (g129State) {
            1 -> {
                delay(500)
                carDoing.downHero(feiting)
                var index = heros.indexOf(feiting)
                if (index > -1) {
                    while (g129State == 1) {
                        delay(100)
                        if (curGuan > 129) return -1
                    }
                    return index
                }
                return -1
            }

        }
        //目前的卡组下了娇女，副卡要刷魔，而且副卡没有射线，会卡魔，等后面卡组更厉害了，再考虑脚本下俩，否则现在比之前还难刷
//        when (g129State) {
//            1 -> {
//                delay(500)
//                carDoing.downHero(feiting)
//                carDoing.downHero(jiaonv)
//                var index = heros.upAny(jiaonv,feiting)
//                if (index > -1) {
//                    while (g129State == 1) {
//                        delay(100)
//                        if (curGuan > 129) return -1
//                    }
//                    return index
//                }
//                return -1
//            }
//            0 ->{
//                if(jiaonv.isInCar() && feiting.isInCar()){
//                    while (g129State == 0) {
//                        delay(100)
//                        if (curGuan > 129) return -1
//                    }
//                    //这里等state 变回1后，直接递归本方法，去执行 =1 的分支，即下卡
//                    return g129Index(heros)
//                }else{
//                    //这里也上另一个，这样如果运气差，等另一个满了，也就上去了
//                    if(jiaonv.isInCar()){
//                        return heros.upAny(feiting,jiaonv)
//                    }else{
//                        return heros.upAny(jiaonv,feiting)
//                    }
//                }
//            }
//
//        }
        return -1
    }
}