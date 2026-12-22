package tasks.shenhai.zhanjiang

import data.HeroCreator
import kotlinx.coroutines.delay
import tasks.XueLiang
import tasks.shenhai.BaseSimpleSHHeroDoing
import java.awt.event.KeyEvent

class SHTSHeroDoingBo : BaseSimpleSHHeroDoing() {
    val zhanjiang = HeroCreator.zhanjiang.create()
    val nvwang = HeroCreator.nvwang.create()
    val tieqi = HeroCreator.tieqi.create()
    val gugu = HeroCreator.gugu.create()
    val sishen = HeroCreator.sishen.create()
    
    val feiting = HeroCreator.feiting.create()
    val xuemo = HeroCreator.xuemo.create()

    val hunqiu = HeroCreator.hunqiu.create()
    val huanqiu = HeroCreator.huanqiu.create()
    val guangqiu = HeroCreator.guangqiu.create()

    override fun initHeroes() {
        super.initHeroes()
        heros = arrayListOf(zhanjiang,tieqi,xuemo,feiting,sishen,nvwang,hunqiu,huanqiu,guangqiu,gugu)


        addGuanDeal(0) {
            over {
                fulls(gugu, nvwang, sishen, xuemo, tieqi, zhanjiang, feiting)
            }
            chooseHero {
                if(zhanjiang.isInCar() && nvwang.isInCar()){
                    upAny(xuemo,zhanjiang,nvwang,gugu,tieqi,sishen,feiting)
                }else{
                    if(zhanjiang.isInCar()){
                        upAny(nvwang,feiting,zhanjiang)
                    }else{
                        upAny(zhanjiang,nvwang,feiting)
                    }
                }
            }
        }
        changeZhuangbei(31,{longxin})

        gudingShuaQiuTask("hunqiu",49,3000, overGuan = 50)
        gudingShuaQiuTask("hunqiu",59,3000, overGuan = 60)
        gudingShuaQiuTask("hunqiu",69,3000, overGuan = 70)
        gudingShuaQiuTask("hunqiu",79,3000, overGuan = 80)
        gudingShuaQiuTask("hunqiu",89,3000, overGuan = 90)
        gudingShuaQiuTask("hunqiu",99,3000, overGuan = 100)
        gudingShuaQiuTask("hunqiu",109,3000, overGuan = 110)
        gudingShuaQiuTask("hunqiu",119,3000, overGuan = 120)

        curGuanDeal = guanDealList.get(0)
    }
}