package com.example.listadelivros

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.listadelivros.databinding.ActivityMainBinding
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL
import android.widget.AdapterView
import android.database.sqlite.SQLiteDatabase
<<<<<<< HEAD
import android.util.Log

=======
>>>>>>> b2c796ef48b0ee432983c24d480059c0d196bd8e
/*
Nome: Pedro Amaral Machado
RA: 2171392411002

Nome: Rafaela Lima Rodrigues
RA: 2171392411027

Nome: Alan Nogueira da Silva
RA: 2171392321020

Objetivo:
Utilizando as aulas de Android e Kotlin criar um aplicativo simples.
 */
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val GOOGLE_URL = "https://www.googleapis.com/books/v1/volumes?q="

    private val MYMEMORY_URL = "https://api.mymemory.translated.net/get?q=%s!&langpair=%s|%s"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val banco = openOrCreateDatabase("app", MODE_PRIVATE, null)
        banco.execSQL("create table if not exists livro" +
                "(id INTEGER primary key AUTOINCREMENT, titulo varchar(255), urlCapa varchar(255))")



        val listaLivros = arrayListOf<Livro>()
        val livroAdapter = LivroAdapter(this, listaLivros)
        val listaLivrosSalvos = arrayListOf<Livro>()
        val cursor = banco.rawQuery("select titulo, urlCapa from livro", null)
        val indiceTitulo = cursor.getColumnIndex("titulo")
        val indiceUrlCapa = cursor.getColumnIndex("urlCapa")
        var indiceAtual = 0
        cursor.moveToFirst()
        while (indiceAtual < cursor.count){
            indiceAtual++
            listaLivrosSalvos.add(
                Livro(cursor.getString(indiceTitulo),
                    cursor.getString(indiceUrlCapa))
            )
            cursor.moveToNext()
        }
        val livroAdapterSalvo = LivroAdapter(this, listaLivrosSalvos)
        binding.ltLivros.adapter = livroAdapter
        binding.ltLivrosSalvos.adapter = livroAdapterSalvo

        binding.btnBuscar.setOnClickListener {
            val tituloBuscado = binding.txtTitulo.text.toString()
            if (tituloBuscado.isBlank()) {
                binding.txtTitulo.error = "Digite um título"
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                val resp = URL(GOOGLE_URL + tituloBuscado).readText()
                val itens = JSONObject(resp).getJSONArray("items")
                val novosLivros = arrayListOf<Livro>()

                for (i in 0..itens.length()-1) {
                    val item = itens.getJSONObject(i).getJSONObject("volumeInfo")
                    val titulo = item.optString("title", "Título desconhecido")
                    val capaLivro = item.optJSONObject("imageLinks")?.optString("thumbnail") ?: ""
                    val capaLivroHttps = capaLivro.replace("http", "https")
                    Log.i("capa", capaLivroHttps)
                    val lingua = item.optString("language") ?: ""
                    novosLivros.add(Livro(titulo, capaLivroHttps, lingua))
                }

                for (i in 0..novosLivros.size-1){
                    val livro = novosLivros[i]
                    val lingua = livro.getLingua()
                    if (lingua.isNotBlank() && lingua.lowercase() != "pt" && lingua.lowercase() != "pt-br" && (lingua.length == 2 || lingua.matches(Regex("^[a-zA-z]-[a-zA-z]$")))){
                        val respTraducao = URL(
                            String.format(MYMEMORY_URL, livro.getTitulo(), livro.getLingua(), "pt-BR")
                        ).readText()
                        val tituloTraduzido = JSONObject(respTraducao).getJSONObject("responseData")
                            .optString("translatedText")?: livro.getTitulo()

                        livro.setTitulo(tituloTraduzido)
                        novosLivros[i] = livro
                    }

                }


                withContext(Dispatchers.Main) {
                    livroAdapter.clear()
                    livroAdapter.addAll(novosLivros)
                    binding.ltLivros.setOnItemClickListener { adapterView: AdapterView<*>, view, position: Int, id: Long ->
                        val item = livroAdapter.getItem(position)
                        livroAdapterSalvo.add(item)
                        banco.execSQL("insert into livro(titulo, urlCapa) " +
                                "values('${item!!.getTitulo()}', '${item.getUrlLivro()}')")
                        binding.txtTitulo.text.clear()
                        livroAdapter.clear()
                    }
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
