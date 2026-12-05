package com.guilherme.meutreino.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.guilherme.meutreino.data.AppDatabase
import com.guilherme.meutreino.data.Exercicio
import com.guilherme.meutreino.data.PesoHistorico
import com.guilherme.meutreino.data.Treino
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class TreinoViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).treinoDao()

    val treinos: Flow<List<Treino>> = dao.listarTreinos()

    private val _seedFeito = MutableStateFlow(false)
    val seedFeito: StateFlow<Boolean> = _seedFeito.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.contarTreinos() == 0) {
                semearTreinoA()
            }
            _seedFeito.value = true
        }
    }

    fun exerciciosDoTreino(treinoId: Long): Flow<List<Exercicio>> =
        dao.listarExercicios(treinoId)

    fun pesosDoExercicio(exercicioId: Long): Flow<List<PesoHistorico>> =
        dao.listarPesos(exercicioId)

    // ---------- Treinos ----------

    fun adicionarTreino(nome: String, tipo: String, anotacoes: String = "") {
        viewModelScope.launch {
            dao.inserirTreino(Treino(nome = nome.trim(), tipo = tipo.trim(), anotacoes = anotacoes))
        }
    }

    fun atualizarTreino(treino: Treino) {
        viewModelScope.launch { dao.atualizarTreino(treino) }
    }

    fun excluirTreino(treino: Treino) {
        viewModelScope.launch { dao.excluirTreino(treino) }
    }

    // ---------- Exercícios ----------

    fun adicionarExercicio(
        treinoId: Long,
        nome: String,
        series: Int,
        repeticoes: Int,
        anotacoes: String = ""
    ) {
        viewModelScope.launch {
            dao.inserirExercicio(
                Exercicio(
                    treinoId = treinoId,
                    nome = nome.trim(),
                    series = series,
                    repeticoes = repeticoes,
                    anotacoes = anotacoes
                )
            )
        }
    }

    fun atualizarExercicio(exercicio: Exercicio) {
        viewModelScope.launch { dao.atualizarExercicio(exercicio) }
    }

    fun excluirExercicio(exercicio: Exercicio) {
        viewModelScope.launch { dao.excluirExercicio(exercicio) }
    }

    // ---------- Pesos / histórico ----------

    fun registrarPeso(exercicioId: Long, pesoKg: Double, observacao: String = "") {
        viewModelScope.launch {
            dao.inserirPeso(
                PesoHistorico(
                    exercicioId = exercicioId,
                    pesoKg = pesoKg,
                    dataMillis = System.currentTimeMillis(),
                    observacao = observacao.trim()
                )
            )
        }
    }

    fun excluirPeso(peso: PesoHistorico) {
        viewModelScope.launch { dao.excluirPeso(peso) }
    }

    // ---------- Dados iniciais: Treino A do print do Google Keep ----------

    private suspend fun semearTreinoA() {
        val treinoId = dao.inserirTreino(
            Treino(nome = "Treino A", tipo = "Costas/bíceps")
        )
        val dia = Calendar.getInstance()

        fun dataHaDias(diasAtras: Int): Long {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -diasAtras)
            return c.timeInMillis
        }

        suspend fun exercicioComPesos(
            nome: String,
            series: Int,
            repeticoes: Int,
            anotacoes: String,
            pesos: List<Double>
        ) {
            val exId = dao.inserirExercicio(
                Exercicio(
                    treinoId = treinoId,
                    nome = nome,
                    series = series,
                    repeticoes = repeticoes,
                    anotacoes = anotacoes
                )
            )
            // O último peso da lista é o mais recente.
            pesos.forEachIndexed { index, peso ->
                val diasAtras = (pesos.size - 1 - index) * 7
                dao.inserirPeso(
                    PesoHistorico(
                        exercicioId = exId,
                        pesoKg = peso,
                        dataMillis = dataHaDias(diasAtras),
                        observacao = ""
                    )
                )
            }
        }

        exercicioComPesos(
            nome = "Remada baixa aberta",
            series = 3, repeticoes = 10,
            anotacoes = "Travando escápula: 32kg, 36kg, 41kg\nO de remo mas usando a barra gigante, lembrar de deixar a perna bem aberta",
            pesos = listOf(32.0, 36.0, 41.0)
        )
        exercicioComPesos(
            nome = "Remada triângulo",
            series = 3, repeticoes = 10,
            anotacoes = "O de remo com triângulo, dica: tronco não pode inclinar pra trás",
            pesos = listOf(32.0, 36.0, 36.0, 41.0)
        )
        exercicioComPesos(
            nome = "Puxada frente aberta",
            series = 3, repeticoes = 10,
            anotacoes = "Perto do remo tem o esquema de puxar barra sentado, é esse",
            pesos = listOf(39.0, 47.3)
        )
        exercicioComPesos(
            nome = "Pulldown corda",
            series = 3, repeticoes = 10,
            anotacoes = "14kg cada braço\nCordinha clássica",
            pesos = listOf(27.0, 32.0, 36.0, 34.3)
        )
        exercicioComPesos(
            nome = "Rosca martelo",
            series = 3, repeticoes = 10,
            anotacoes = "Levanta com os halteres na vertical até o final",
            pesos = listOf(5.0, 6.0, 8.0, 9.0)
        )
        @Suppress("UNUSED_VARIABLE")
        val unused = dia
    }
}
