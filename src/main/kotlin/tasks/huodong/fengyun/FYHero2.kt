package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero2 : BaseFengYun() {

    val tieqi = HeroCreator.gugong.create()
    val hugong = HeroCreator.hugong.create()
    val guangqiu = HeroCreator.guangqiu.create()
    val feiji = HeroCreator.feiji.create()
    val shenv = HeroCreator.shenv.create()
    val houyi = HeroCreator.houyi.create()
    val bingqi = HeroCreator.bingqi.create()
    val gugu = HeroCreator.gugu.create()
    val bingqiu = HeroCreator.bingqiu.create()
    val baoku = HeroCreator.baoku.create()

    override fun initHeroes() {
        heros = arrayListOf(tieqi, hugong, shenv, houyi, bingqi, bingqiu, gugu, guangqiu, feiji, baoku)
        upHeros = arrayListOf( hugong, feiji, gugu, bingqi, houyi,tieqi, baoku)

        super.initHeroes()

    }
}