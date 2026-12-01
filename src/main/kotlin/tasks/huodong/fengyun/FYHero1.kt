package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero1 : BaseFengYun() {

    val dianfa = HeroCreator.dianfa.create()
    val tianshi = HeroCreator.tianshi.create()
    val guangqiu = HeroCreator.guangqiu.create()
    val moqiu = HeroCreator.moqiu.create()
    val bingniao = HeroCreator.bingniao.create()
    val shengqi = HeroCreator.shengqi.create()
    val nvyao = HeroCreator.nvyao.create()
    val sishen = HeroCreator.sishen.create()
    val xiaoye = HeroCreator.xiaoye.create()
    val shexian = HeroCreator.shexian.create()

    override fun initHeroes() {
        heros = arrayListOf(dianfa, tianshi, bingniao, shengqi, nvyao, xiaoye, sishen, guangqiu, moqiu, shexian)
        upHeros = arrayListOf(dianfa, tianshi, bingniao, sishen, xiaoye, shengqi, shexian)

        super.initHeroes()

    }
}