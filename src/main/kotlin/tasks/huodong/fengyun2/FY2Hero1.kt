package tasks.huodong.fengyun2

import App
import data.HeroBean
import data.HeroCreator
import kotlinx.coroutines.delay
import log
import tasks.SimpleHeZuoHeroDoing

open class FY2Hero1 : SimpleHeZuoHeroDoing() {

    val dianfa  = HeroCreator.dianfa.create()
    val tianshi  = HeroCreator.tianshi.create()
    val bingniao  = HeroCreator.bingniao.create()
    val yanmo  = HeroCreator.yanmo.create()
    val gugu  = HeroCreator.gugu.create()
    val niutou  = HeroCreator.niutou.create()
    val huanqiu  = HeroCreator.huanqiu.create()
    val nvyao  = HeroCreator.nvyao.create()
    val guangqiu  = HeroCreator.guangqiu.create()
    val shexian  = HeroCreator.shexian.create()


    override fun initHeroes() {
        super.initHeroes()
        heros = arrayListOf(dianfa,tianshi,bingniao,yanmo,gugu,niutou,huanqiu,nvyao,guangqiu,shexian)

        addGuanDealWithHerosFull(0,listOf(dianfa,tianshi,bingniao
        ,yanmo,gugu,niutou,shexian))


        changeZhuangbei(40){qiangxi}
        changeZhuangbei(140){longxin}




        curGuanDeal = guanDealList[0]
    }

}