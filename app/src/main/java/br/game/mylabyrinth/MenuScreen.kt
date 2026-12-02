
package br.game.mylabyrinth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MyLabyrinthApp() {

    var tela by remember {
        mutableStateOf("menu")
    }

    var faseSelecionada by remember {
        mutableIntStateOf(1)
    }

    // Guarda a maior fase já desbloqueada
    var maiorFaseDesbloqueada by remember {
        mutableIntStateOf(1)
    }

    when (tela) {

        "menu" -> {

            MenuPrincipal(
                onJogar = {
                    tela = "fases"
                }
            )
        }

        "fases" -> {

            SelecaoFases(
                maiorFaseDesbloqueada = maiorFaseDesbloqueada,

                onVoltar = {
                    tela = "menu"
                },

                onSelecionarFase = { fase ->
                    faseSelecionada = fase
                    tela = "jogo"
                },

                onLiberarTodas = {
                    maiorFaseDesbloqueada = 12
                }
            )
        }

        "jogo" -> {

            GameScreen(
                fase = faseSelecionada,

                onVoltar = {
                    tela = "fases"
                },

                onFaseConcluida = {

                    // Desbloqueia a próxima fase
                    if (
                        faseSelecionada == maiorFaseDesbloqueada &&
                        maiorFaseDesbloqueada < 12
                    ) {
                        maiorFaseDesbloqueada++
                    }
                }
            )
        }
    }
}


// MENU PRINCIPAL

@Composable
fun MenuPrincipal(
    onJogar: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF514A45)),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {

            Text(
                text = "MY LABYRINTH",
                color = Color.White,
                fontSize = 35.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Encontre o caminho",
                color = Color(0xFFC2B8A9),
                fontSize = 16.sp
            )

            Button(
                onClick = onJogar,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7446A8)
                ),

                shape = RoundedCornerShape(12.dp),

                modifier = Modifier
                    .width(220.dp)
                    .height(55.dp)
            ) {

                Text(
                    text = "JOGAR",
                    fontSize = 18.sp
                )
            }
        }
    }
}


// SELEÇÃO DE FASES

@Composable
fun SelecaoFases(
    maiorFaseDesbloqueada: Int,
    onVoltar: () -> Unit,
    onSelecionarFase: (Int) -> Unit,
    onLiberarTodas: () -> Unit
) {

    val nomesFases = listOf(
        "O COMEÇO",
        "OUTRO LADO",
        "MUNDO INSTÁVEL",
        "ÚLTIMA DIMENSÃO",
        "A PRIMEIRA PORTA",
        "PORTAS DUPLAS",
        "DIREÇÕES",
        "TRÊS CAMINHOS",
        "QUATRO DESAFIOS",
        "DESAFIO FINAL",
        "CAMINHO DAS BOLINHAS",
        "AS CINCO BOLINHAS"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF514A45))
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = 35.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "ESCOLHA UMA FASE",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            // MOSTRAR AS 12 FASES

            for (numero in 1..12) {

                BotaoFase(
                    numero = numero,
                    nome = nomesFases[numero - 1],

                    desbloqueada =
                        maiorFaseDesbloqueada >= numero,

                    onClick = {
                        onSelecionarFase(numero)
                    }
                )
            }

            // LIBERAR TODAS AS FASES

            Button(
                onClick = onLiberarTodas,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9A6B35)
                ),

                shape = RoundedCornerShape(12.dp),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {

                Text(
                    text = "LIBERAR TODAS AS FASES",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // BOTÃO VOLTAR NO FINAL DA LISTA

            Button(
                onClick = onVoltar,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7446A8)
                ),

                shape = RoundedCornerShape(12.dp),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {

                Text(
                    text = "VOLTAR",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


// BOTÃO REUTILIZÁVEL DAS FASES

@Composable
fun BotaoFase(
    numero: Int,
    nome: String,
    desbloqueada: Boolean,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,

        enabled = desbloqueada,

        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF7446A8),
            disabledContainerColor = Color(0xFF383431)
        ),

        shape = RoundedCornerShape(12.dp),

        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {

        Text(
            text = if (desbloqueada) {
                "FASE $numero - $nome"
            } else {
                "FASE $numero - BLOQUEADA"
            },

            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
