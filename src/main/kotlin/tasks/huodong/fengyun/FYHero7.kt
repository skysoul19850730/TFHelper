package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero7 : BaseFengYun() {

    val dianfa = HeroCreator.dianfa.create()
    val longwang = HeroCreator.longwang.create() 
    val bingniao = HeroCreator.bingniao.create()
    val zhongkui = HeroCreator.zhongkui.create()
    val gugu = HeroCreator.gugu.create()
    val sishen = HeroCreator.sishen.create()

    val bingqi = HeroCreator.bingqi.create()

    val guangqiu = HeroCreator.guangqiu.create()
    val bingqiu = HeroCreator.bingqiu.create()
    val baoku = HeroCreator.baoku.create()

    override fun initHeroes() {
        heros = arrayListOf(dianfa, longwang, bingniao, zhongkui, bingqi, sishen, gugu, guangqiu, bingqiu, baoku)
        upHeros = arrayListOf( dianfa, longwang, bingniao, zhongkui, gugu,sishen, baoku)

        super.initHeroes()

    }
}