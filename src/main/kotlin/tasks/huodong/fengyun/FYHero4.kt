package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero4 : BaseFengYun() {

    val shuiling = HeroCreator.shuiling.create()
    val huoling = HeroCreator.huoling.create() 
    val fengling = HeroCreator.fengling.create()
    val saman = HeroCreator.saman.create()
    val gugu = HeroCreator.gugu.create()
    val xiaoye = HeroCreator.xiaoye.create()

    val shenv = HeroCreator.shenv.create()

    val guangqiu = HeroCreator.guangqiu.create()
    val bingqiu = HeroCreator.bingqiu.create()
    val shexian = HeroCreator.shexian.create()

    override fun initHeroes() {
        heros = arrayListOf(shuiling, huoling, fengling, saman, shenv, xiaoye, gugu, guangqiu, bingqiu, shexian)
        upHeros = arrayListOf( shuiling, huoling, fengling, saman, gugu,xiaoye, shexian)

        super.initHeroes()

    }
}