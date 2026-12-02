
package br.game.mylabyrinth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

@Composable
fun GameScreen(
    fase: Int = 1,
    onVoltar: () -> Unit = {},
    onFaseConcluida: () -> Unit = {}
) {
    var atualizarTela by remember(fase) { mutableIntStateOf(0) }
    var angulo by remember(fase) { mutableFloatStateOf(0f) }
    var mundoInvertido by remember(fase) { mutableStateOf(false) }
    var faseConcluida by remember(fase) { mutableStateOf(false) }

    var etapaFase9 by remember(fase) { mutableIntStateOf(0) }

    var aguardandoSairDoBuraco by remember(fase) {
        mutableStateOf(false)
    }

    var posicaoBuracoX by remember(fase) {
        mutableFloatStateOf(0f)
    }

    var posicaoBuracoY by remember(fase) {
        mutableFloatStateOf(0f)
    }

    var raioBuracoBloqueado by remember(fase) {
        mutableFloatStateOf(0f)
    }

    // COLETA DAS FASES 11 E 12

    val bolinhasColetadas = remember(fase) {
        mutableStateListOf<Int>()
    }

    val faseComColeta = fase == 11 || fase == 12

    val quantidadeNecessaria = when (fase) {
        11 -> 3
        12 -> 5
        else -> 0
    }

    val todasBolinhasColetadas =
        faseComColeta &&
                bolinhasColetadas.size >= quantidadeNecessaria

    // MAPAS

    val mapaFase1 = remember(fase) { criarFase1() }

    val mapaNormal2 = remember(fase) { criarFase2() }
    val mapaInvertido2 = remember(fase) { criarFase2Invertida() }

    val mapaNormal3 = remember(fase) { criarFase3() }
    val mapaInvertido3 = remember(fase) { criarFase3Invertida() }

    val mapaNormal4 = remember(fase) { criarFase4() }
    val mapaInvertido4 = remember(fase) { criarFase4Invertida() }

    val mapaFase5 = remember(fase) { criarFase5() }
    val mapaFase6 = remember(fase) { criarFase6() }
    val mapaFase7 = remember(fase) { criarFase7() }

    val mapaFase8 = remember(fase) { criarFase8() }
    val mapaInvertido8 = remember(fase) { criarFase8Invertida() }

    val mapaFase9 = remember(fase) { criarFase9() }
    val mapaInvertido9 = remember(fase) { criarFase9Invertida() }

    val mapaFase10 = remember(fase) { criarFase10() }
    val mapaInvertido10 = remember(fase) { criarFase10Invertida() }

    val mapaFase11 = remember(fase) { criarFase11() }
    val mapaFase12 = remember(fase) { criarFase12() }

    // MUNDO NORMAL

    val mapaAtualNormal = when (fase) {
        1 -> mapaFase1
        2 -> mapaNormal2
        3 -> mapaNormal3
        4 -> mapaNormal4
        5 -> mapaFase5
        6 -> mapaFase6
        7 -> mapaFase7
        8 -> mapaFase8
        9 -> mapaFase9
        10 -> mapaFase10
        11 -> mapaFase11
        12 -> mapaFase12
        else -> mapaFase1
    }

    // MUNDO INVERTIDO

    val mapaAtualInvertido = when (fase) {
        2 -> mapaInvertido2
        3 -> mapaInvertido3
        4 -> mapaInvertido4
        8 -> mapaInvertido8
        9 -> mapaInvertido9
        10 -> mapaInvertido10
        else -> mapaFase1
    }

    val usaMundoInvertido =
        fase in 2..4 || fase in 8..10

    val mapa = if (mundoInvertido && usaMundoInvertido) {
        mapaAtualInvertido
    } else {
        mapaAtualNormal
    }

    // LOOP PRINCIPAL

    LaunchedEffect(fase) {
        var ultimoTempo = withFrameNanos { it }

        while (true) {
            val tempoAtual = withFrameNanos { it }

            val deltaTime =
                ((tempoAtual - ultimoTempo) / 1_000_000_000f)
                    .coerceAtMost(0.033f)

            ultimoTempo = tempoAtual

            val mapaAtual = if (mundoInvertido && usaMundoInvertido) {
                mapaAtualInvertido
            } else {
                mapaAtualNormal
            }

            if (!faseConcluida) {

                // MOVIMENTO

                aplicarGravidade(
                    bola = mapaAtual.bola,
                    paredes = mapaAtual.paredes,
                    deltaTime = deltaTime,
                    angulo = angulo,
                    portas = mapaAtual.portas
                )

                // TROCA DE DIMENSÃO

                if (usaMundoInvertido) {

                    if (aguardandoSairDoBuraco) {
                        val dx = mapaAtual.bola.x - posicaoBuracoX
                        val dy = mapaAtual.bola.y - posicaoBuracoY

                        val distancia = sqrt(dx * dx + dy * dy)

                        if (
                            distancia >
                            raioBuracoBloqueado +
                            mapaAtual.bola.raio + 8f
                        ) {
                            aguardandoSairDoBuraco = false
                        }
                    }

                    if (!aguardandoSairDoBuraco) {

                        val indiceBuraco = if (fase == 9) {
                            when {
                                !mundoInvertido && etapaFase9 == 0 -> 0
                                mundoInvertido && etapaFase9 == 1 -> 1
                                else -> -1
                            }
                        } else {
                            mapaAtual.buracos.indexOfFirst { buraco ->
                                val dx = mapaAtual.bola.x - buraco.x
                                val dy = mapaAtual.bola.y - buraco.y

                                sqrt(dx * dx + dy * dy) <
                                        buraco.raio + mapaAtual.bola.raio
                            }
                        }

                        if (indiceBuraco >= 0) {
                            val buraco =
                                mapaAtual.buracos.getOrNull(indiceBuraco)

                            if (buraco != null) {
                                val dx = mapaAtual.bola.x - buraco.x
                                val dy = mapaAtual.bola.y - buraco.y

                                val distancia = sqrt(dx * dx + dy * dy)

                                if (
                                    distancia <
                                    buraco.raio + mapaAtual.bola.raio
                                ) {
                                    val outroMapa = if (mundoInvertido) {
                                        mapaAtualNormal
                                    } else {
                                        mapaAtualInvertido
                                    }

                                    posicaoBuracoX = buraco.x
                                    posicaoBuracoY = buraco.y
                                    raioBuracoBloqueado = buraco.raio

                                    aguardandoSairDoBuraco = true

                                    outroMapa.bola.x = mapaAtual.bola.x
                                    outroMapa.bola.y = mapaAtual.bola.y

                                    outroMapa.bola.velocidadeX =
                                        mapaAtual.bola.velocidadeX

                                    outroMapa.bola.velocidadeY =
                                        mapaAtual.bola.velocidadeY

                                    mundoInvertido = !mundoInvertido

                                    if (fase == 9) {
                                        etapaFase9++
                                    }
                                }
                            }
                        }
                    }
                }

                // COLETAR BOLINHAS
                // ESTA MECÂNICA SÓ FUNCIONA NAS FASES 11 E 12

                if (faseComColeta) {
                    mapaAtualNormal.bolinhas.forEachIndexed { indice, bolinha ->

                        if (indice !in bolinhasColetadas) {
                            val dx = mapaAtualNormal.bola.x - bolinha.x
                            val dy = mapaAtualNormal.bola.y - bolinha.y

                            val distancia = sqrt(dx * dx + dy * dy)

                            if (
                                distancia <
                                bolinha.raio + mapaAtualNormal.bola.raio
                            ) {
                                bolinhasColetadas.add(indice)
                            }
                        }
                    }
                }

                // VERIFICAR PORTAL

                // Fases 1 a 10: portal funciona normalmente.
                // Fase 11: precisa coletar 3 bolinhas.
                // Fase 12: precisa coletar 5 bolinhas.

                val coletaLiberada = when (fase) {
                    11 -> bolinhasColetadas.size >= 3
                    12 -> bolinhasColetadas.size >= 5
                    else -> true
                }

                // A fase 9 mantém sua condição especial.
                // Todas as outras fases não dependem dessa etapa.

                val etapaLiberada = if (fase == 9) {
                    !mundoInvertido && etapaFase9 >= 2
                } else {
                    true
                }

                // Seleciona o mapa que está ativo neste momento.

                val mapaPortal = if (
                    mundoInvertido && usaMundoInvertido
                ) {
                    mapaAtualInvertido
                } else {
                    mapaAtualNormal
                }

                val entrouNoPortal =
                    coletaLiberada &&
                            etapaLiberada &&
                            mapaPortal.portais.any { portal ->

                                val dx = mapaPortal.bola.x - portal.x
                                val dy = mapaPortal.bola.y - portal.y

                                sqrt(dx * dx + dy * dy) <
                                        portal.raio + mapaPortal.bola.raio
                            }

                if (entrouNoPortal && !faseConcluida) {
                    faseConcluida = true
                    onFaseConcluida()
                }
            }

            atualizarTela++
        }
    }

    // CORES

    val corFundo = if (
        mundoInvertido && usaMundoInvertido
    ) {
        Color(0xFF30283D)
    } else {
        Color(0xFF514A45)
    }

    val corParede = if (
        mundoInvertido && usaMundoInvertido
    ) {
        Color(0xFF171321)
    } else {
        Color(0xFF171513)
    }

    // TELA

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundo)
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            atualizarTela

            val larguraMapa = 600f
            val alturaMapa = 600f

            val escala = minOf(
                size.width / larguraMapa,
                size.height / alturaMapa
            )

            val deslocamentoX =
                (size.width - larguraMapa * escala) / 2

            val deslocamentoY =
                (size.height - alturaMapa * escala) / 2

            scale(
                scale = escala,
                pivot = Offset.Zero
            ) {
                translate(
                    left = deslocamentoX / escala,
                    top = deslocamentoY / escala
                ) {
                    rotate(
                        degrees = angulo,
                        pivot = Offset(300f, 300f)
                    ) {

                        // FUNDO

                        drawRect(
                            color = corFundo,
                            size = Size(larguraMapa, alturaMapa)
                        )

                        // PAREDES

                        mapa.paredes.forEach { parede ->
                            drawRect(
                                color = corParede,
                                topLeft = Offset(parede.x, parede.y),
                                size = Size(
                                    parede.largura,
                                    parede.altura
                                )
                            )
                        }

                        // PORTAS

                        mapa.portas.forEach { porta ->
                            val liberada =
                                portaEstaLiberada(porta, angulo)

                            val corPorta = if (liberada) {
                                Color(0xFF35C879)
                            } else {
                                Color(0xFFE69B36)
                            }

                            val centroX =
                                porta.x + porta.largura / 2f

                            val centroY =
                                porta.y + porta.altura / 2f

                            drawRect(
                                color = corPorta,
                                topLeft = Offset(porta.x, porta.y),
                                size = Size(
                                    porta.largura,
                                    porta.altura
                                )
                            )

                            drawRect(
                                color = Color.White,
                                topLeft = Offset(porta.x, porta.y),
                                size = Size(
                                    porta.largura,
                                    porta.altura
                                ),
                                style = Stroke(width = 3f)
                            )

                            rotate(
                                degrees = porta.direcaoInicial,
                                pivot = Offset(centroX, centroY)
                            ) {
                                val tamanho = 24f

                                drawLine(
                                    color = Color.White,
                                    start = Offset(
                                        centroX - tamanho,
                                        centroY
                                    ),
                                    end = Offset(
                                        centroX + tamanho,
                                        centroY
                                    ),
                                    strokeWidth = 5f
                                )

                                drawLine(
                                    color = Color.White,
                                    start = Offset(
                                        centroX + tamanho,
                                        centroY
                                    ),
                                    end = Offset(
                                        centroX + tamanho - 10f,
                                        centroY - 10f
                                    ),
                                    strokeWidth = 5f
                                )

                                drawLine(
                                    color = Color.White,
                                    start = Offset(
                                        centroX + tamanho,
                                        centroY
                                    ),
                                    end = Offset(
                                        centroX + tamanho - 10f,
                                        centroY + 10f
                                    ),
                                    strokeWidth = 5f
                                )
                            }
                        }

                        // BURACOS

                        val buracosVisiveis = if (fase == 9) {
                            when {
                                !mundoInvertido && etapaFase9 == 0 ->
                                    mapa.buracos.take(1)

                                mundoInvertido && etapaFase9 == 1 ->
                                    mapa.buracos.drop(1).take(1)

                                else -> emptyList()
                            }
                        } else {
                            mapa.buracos
                        }

                        buracosVisiveis.forEach { buraco ->
                            drawCircle(
                                color = Color(0xFF171513),
                                radius = buraco.raio,
                                center = Offset(buraco.x, buraco.y)
                            )

                            drawCircle(
                                color = Color(0xFF9B59B6),
                                radius = buraco.raio,
                                center = Offset(buraco.x, buraco.y),
                                style = Stroke(width = 3f)
                            )
                        }

                        // BOLINHAS COLETÁVEIS

                        if (faseComColeta) {
                            mapa.bolinhas.forEachIndexed { indice, bolinha ->

                                if (indice !in bolinhasColetadas) {
                                    drawCircle(
                                        color = Color(0xFFFFD740),
                                        radius = bolinha.raio,
                                        center = Offset(
                                            bolinha.x,
                                            bolinha.y
                                        )
                                    )

                                    drawCircle(
                                        color = Color.White,
                                        radius = bolinha.raio,
                                        center = Offset(
                                            bolinha.x,
                                            bolinha.y
                                        ),
                                        style = Stroke(width = 2f)
                                    )
                                }
                            }
                        }

                        // PORTAIS

                        val portalLiberado = when (fase) {
                            11, 12 -> todasBolinhasColetadas
                            else -> true
                        }

                        mapa.portais.forEach { portal ->
                            drawCircle(
                                color = if (portalLiberado) {
                                    Color(0xFF35C879)
                                } else {
                                    Color(0xFF9B59B6)
                                },
                                radius = portal.raio,
                                center = Offset(portal.x, portal.y)
                            )

                            drawCircle(
                                color = Color.White,
                                radius = portal.raio,
                                center = Offset(portal.x, portal.y),
                                style = Stroke(width = 3f)
                            )
                        }

                        // BOLA DO JOGADOR

                        drawCircle(
                            color = Color.White,
                            radius = mapa.bola.raio,
                            center = Offset(
                                mapa.bola.x,
                                mapa.bola.y
                            )
                        )
                    }
                }
            }
        }

        // NOME DA FASE

        Text(
            text = if (usaMundoInvertido) {
                if (mundoInvertido) {
                    "MUNDO INVERTIDO"
                } else {
                    "MUNDO NORMAL"
                }
            } else {
                "FASE $fase"
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 55.dp),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        // PROGRESSO DA FASE 9

        if (fase == 9) {
            val textoEtapa = when (etapaFase9) {
                0 -> "OBJETIVO: ENCONTRE O PRIMEIRO BURACO"
                1 -> "OBJETIVO: ENCONTRE O SEGUNDO BURACO"
                else -> "OBJETIVO: ALCANCE O PORTAL"
            }

            Text(
                text = textoEtapa,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 85.dp),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // CONTADOR DE BOLINHAS

        if (faseComColeta) {
            Text(
                text = "BOLINHAS: ${bolinhasColetadas.size}/$quantidadeNecessaria",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 85.dp),
                color = Color(0xFFFFD740),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (todasBolinhasColetadas) {
                    "PORTAL LIBERADO!"
                } else {
                    "COLETE AS BOLINHAS PARA LIBERAR O PORTAL"
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 110.dp),
                color = if (todasBolinhasColetadas) {
                    Color(0xFF35C879)
                } else {
                    Color.White
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // BOTÃO VOLTAR

        Button(
            onClick = onVoltar,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(
                    start = 20.dp,
                    top = 50.dp
                )
        ) {
            Text("VOLTAR")
        }

        // CONTROLES DE ROTAÇÃO

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp),
            horizontalArrangement = Arrangement.spacedBy(35.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(65.dp)
                    .background(
                        Color(0xFF292522),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        angulo -= 90f
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↶",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .size(65.dp)
                    .background(
                        Color(0xFF292522),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        angulo += 90f
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↷",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // FASE CONCLUÍDA

        if (faseConcluida) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xDD171513)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = if (fase == 12) {
                            "JOGO CONCLUÍDO!"
                        } else {
                            "FASE CONCLUÍDA!"
                        },
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Button(onClick = onVoltar) {
                        Text("VOLTAR AO MENU DE FASES")
                    }
                }
            }
        }
    }
}
