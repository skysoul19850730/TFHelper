package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero3 : BaseFengYun() {

    val dianfa = HeroCreator.dianfa.create()
    val zhanjiang = HeroCreator.zhanjiang.create()
    val guangqiu = HeroCreator.guangqiu.create()
    val moqiu = HeroCreator.moqiu.create()
    val xuemo = HeroCreator.xuemo.create()
    val jiaonv = HeroCreator.jiaonv.create()
    val bingqi = HeroCreator.bingqi.create()
    val gugu = HeroCreator.gugu.create()
    val xiaoye = HeroCreator.xiaoye.create()
    val shexian = HeroCreator.shexian.create()

    override fun initHeroes() {
        heros = arrayListOf(dianfa, zhanjiang, xuemo, jiaonv, bingqi, xiaoye, gugu, guangqiu, moqiu, shexian)
        upHeros = arrayListOf( zhanjiang, xuemo, gugu, xiaoye, jiaonv,dianfa, shexian)

        super.initHeroes()

    }
}