package com.example.listadelivros

class Livro(private var titulo: String, private var urlLivro: String, private var lingua:String = "pt-BR") {


    fun getTitulo():String{
        return this.titulo
    }

    fun setTitulo(titulo:String): Unit{
        this.titulo = titulo
    }

    fun getUrlLivro():String{
        return this.urlLivro
    }

    fun setUrlLivro(urlLivro:String):Unit{
        this.urlLivro = urlLivro
    }

    fun getLingua(): String{
        return this.lingua
    }

    fun setLingua(lingua:String): Unit{
        this.lingua = lingua
    }


}