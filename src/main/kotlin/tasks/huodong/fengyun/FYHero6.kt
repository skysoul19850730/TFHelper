package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero6 : BaseFengYun() {

    val shuiling = HeroCreator.shuiling.create()
    val mengyan = HeroCreator.mengyan.create() 
    val fengling = HeroCreator.fengling.create()
    val dianfa = HeroCreator.dianfa.create()
    val dasheng = HeroCreator.dasheng.create()
    val gugu = HeroCreator.gugu.create()
    val yuren = HeroCreator.yuren.create()

    val daoke = HeroCreator.daoke.create()
    val guangqiu = HeroCreator.guangqiu.create()
    val bingqiu = HeroCreator.bingqiu.create()

    override fun initHeroes() {
        heros = arrayListOf(shuiling, mengyan, fengling, dianfa, yuren, gugu, dasheng, daoke, guangqiu, bingqiu)
        upHeros = arrayListOf( shuiling, mengyan, fengling, yuren, dasheng,gugu)

        addGuanDeal(0) {
            over { fulls(*upHeros.toTypedArray())}
            chooseHero {
                if(mengyan.isInCar() && dasheng.isInCar()){
                    upAny(upHeros)
                }else{
                    upAny(mengyan,dasheng)
                }
            }
        }

        curGuanDeal = guanDealList[0]
    }
}