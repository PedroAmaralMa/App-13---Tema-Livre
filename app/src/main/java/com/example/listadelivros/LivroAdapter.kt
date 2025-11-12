package com.example.listadelivros

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide


class LivroAdapter(private val context:Context, private val livros:List<Livro>) :ArrayAdapter<Livro>(context, 0, livros) {
    override fun getView(position: Int, convertView: View?, parent:ViewGroup): View{
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_lista, parent, false)
        val livro = livros[position]
        val imagem = view.findViewById<ImageView>(R.id.capaLivro)
        val titulo = view.findViewById<TextView>(R.id.tituloLivro)
        titulo.text = livro.getTitulo()
        Glide.with(context)
            .load(livro.getUrlLivro())
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(imagem)
        return view
    }
}