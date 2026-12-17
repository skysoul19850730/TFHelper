package tasks.huodong.fengyun

import data.HeroCreator

/**
 *@author shenqichao
 *Created on 2026/12/1
 *@Description
 */
class FYHero5 : BaseFengYun() {

    val zhanjiang = HeroCreator.zhanjiang.create()
    val nvwang = HeroCreator.nvwang.create() 
    val shahuang = HeroCreator.shahuang.create()
    val saman = HeroCreator.saman.create()
    val jiaonv = HeroCreator.jiaonv.create()
    val xiaoye = HeroCreator.xiaoye.create()
    val sishen = HeroCreator.sishen.create()

    val guangqiu = HeroCreator.guangqiu.create()
    val moqiu = HeroCreator.moqiu.create()
    val shexian = HeroCreator.shexian.create()

    override fun initHeroes() {
        heros = arrayListOf(zhanjiang, nvwang, shahuang, saman, sishen, xiaoye, jiaonv, guangqiu, moqiu, shexian)
        upHeros = arrayListOf( zhanjiang, nvwang, shahuang, sishen, jiaonv,xiaoye, shexian)

        addGuanDeal(0) {
            over { fulls(*upHeros.toTypedArray())}
            chooseHero {
                if(zhanjiang.isInCar() && nvwang.isInCar()){
                    upAny(upHeros)
                }else{
                    upAny(zhanjiang,nvwang)
                }
            }
        }

        curGuanDeal = guanDealList[0]
    }
}