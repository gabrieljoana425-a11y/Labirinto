
package br.game.mylabyrinth

import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.abs


// MAPA
data class GameMap(
    val bola: Bola,
    val paredes: List<Parede>,
    val buracos: List<Buraco>,
    val portais: List<Portal>,
    val saida: Saida,
    val portas: List<Porta> = emptyList(),
    val bolinhas: List<BolinhaColetavel> = emptyList()
)

// VERIFICAR COLISÃO COM PAREDES
fun verificarColisao(
    bola: Bola,
    parede: Parede
): Boolean {
    return (
            bola.x + bola.raio > parede.x &&
                    bola.x - bola.raio < parede.x + parede.largura &&
                    bola.y + bola.raio > parede.y &&
                    bola.y - bola.raio < parede.y + parede.altura
            )
}

// VERIFICAR SE A BOLA CHEGOU À SAÍDA
fun verificarSaida(
    bola: Bola,
    saida: Saida
): Boolean {
    return (
            bola.x + bola.raio > saida.x &&
                    bola.x - bola.raio < saida.x + saida.largura &&
                    bola.y + bola.raio > saida.y &&
                    bola.y - bola.raio < saida.y + saida.altura
            )
}

// VERIFICAR SE A PORTA ESTÁ APONTADA PARA BAIXO
fun portaEstaLiberada(
    porta: Porta,
    anguloLabirinto: Float
): Boolean {

    val direcaoAtual =
        ((porta.direcaoInicial + anguloLabirinto) % 360f + 360f) % 360f

    val diferenca = abs(direcaoAtual - 90f)
    val menorDiferenca = minOf(diferenca, 360f - diferenca)

    return menorDiferenca <= 10f
}

// VERIFICAR COLISÃO COM PORTA
fun verificarColisaoPorta(
    bola: Bola,
    porta: Porta
): Boolean {
    return (
            bola.x + bola.raio > porta.x &&
                    bola.x - bola.raio < porta.x + porta.largura &&
                    bola.y + bola.raio > porta.y &&
                    bola.y - bola.raio < porta.y + porta.altura
            )
}

// APLICAR GRAVIDADE E COLISÕES
fun aplicarGravidade(
    bola: Bola,
    paredes: List<Parede>,
    deltaTime: Float,
    angulo: Float,
    portas: List<Porta> = emptyList()
) {

    val gravidade = 980f
    val tempo = deltaTime.coerceAtMost(0.05f)

    val radianos = Math.toRadians(angulo.toDouble()).toFloat()

    val gravidadeX = sin(radianos) * gravidade
    val gravidadeY = cos(radianos) * gravidade

    // TRANSFORMAR PORTAS BLOQUEADAS EM PAREDES
    val portasBloqueadas = portas
        .filter { !portaEstaLiberada(it, angulo) }
        .map {
            Parede(
                it.x,
                it.y,
                it.largura,
                it.altura
            )
        }

    // TODAS AS PAREDES QUE BLOQUEIAM A BOLA
    val obstaculos = paredes + portasBloqueadas

    // MOVIMENTO HORIZONTAL
    bola.velocidadeX += gravidadeX * tempo
    bola.x += bola.velocidadeX * tempo

    obstaculos.forEach { parede ->
        if (verificarColisao(bola, parede)) {

            if (bola.velocidadeX > 0f) {
                bola.x = parede.x - bola.raio
                bola.velocidadeX = 0f

            } else if (bola.velocidadeX < 0f) {
                bola.x = parede.x + parede.largura + bola.raio
                bola.velocidadeX = 0f
            }
        }
    }

    // MOVIMENTO VERTICAL
    bola.velocidadeY += gravidadeY * tempo
    bola.y += bola.velocidadeY * tempo

    obstaculos.forEach { parede ->
        if (verificarColisao(bola, parede)) {

            if (bola.velocidadeY > 0f) {
                bola.y = parede.y - bola.raio
                bola.velocidadeY = 0f

            } else if (bola.velocidadeY < 0f) {
                bola.y = parede.y + parede.altura + bola.raio
                bola.velocidadeY = 0f
            }
        }
    }
}

// FASE 1
fun criarFase1(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            Parede(40f, 180f, 400f, 20f),
            Parede(160f, 360f, 400f, 20f)
        ),

        buracos = emptyList(),

        portais = listOf(
            Portal(500f, 490f, 20f, 2)
        ),

        saida = Saida(470f, 490f, 30f, 30f)
    )
}

// FASE 2 - MUNDO NORMAL
fun criarFase2(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            Parede(140f, 120f, 20f, 220f),
            Parede(140f, 120f, 300f, 20f),
            Parede(280f, 220f, 20f, 220f),
            Parede(280f, 420f, 220f, 20f),
            Parede(420f, 140f, 20f, 160f),
            Parede(420f, 300f, 120f, 20f)
        ),

        buracos = listOf(
            Buraco(220f, 180f, 20f),
            Buraco(480f, 480f, 20f)
        ),

        portais = emptyList(),

        saida = Saida(0f, 0f, 0f, 0f)
    )
}

// FASE 2 - DIMENSÃO INVERTIDA
fun criarFase2Invertida(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            Parede(100f, 160f, 400f, 20f),
            Parede(100f, 160f, 20f, 280f),
            Parede(240f, 260f, 20f, 220f),
            Parede(240f, 460f, 260f, 20f),
            Parede(420f, 160f, 20f, 200f),
            Parede(420f, 360f, 120f, 20f)
        ),

        buracos = listOf(
            Buraco(500f, 120f, 20f),
            Buraco(120f, 490f, 20f)
        ),

        portais = listOf(
            Portal(500f, 490f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f)
    )
}

// FASE 3 - MUNDO NORMAL
fun criarFase3(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            Parede(160f, 120f, 20f, 240f),
            Parede(180f, 340f, 160f, 20f),

            Parede(340f, 180f, 20f, 160f),
            Parede(360f, 180f, 140f, 20f),

            Parede(480f, 200f, 20f, 160f),
            Parede(280f, 400f, 220f, 20f)
        ),

        buracos = listOf(
            Buraco(500f, 100f, 20f),
            Buraco(100f, 480f, 20f)
        ),

        portais = emptyList(),

        saida = Saida(0f, 0f, 0f, 0f)
    )
}

// FASE 3 - DIMENSÃO INVERTIDA
fun criarFase3Invertida(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            Parede(140f, 120f, 20f, 180f),
            Parede(160f, 300f, 140f, 20f),

            Parede(300f, 180f, 20f, 120f),
            Parede(320f, 180f, 180f, 20f),

            Parede(480f, 200f, 20f, 180f),
            Parede(260f, 400f, 240f, 20f)
        ),

        buracos = listOf(
            Buraco(100f, 100f, 20f),
            Buraco(500f, 480f, 20f)
        ),

        portais = listOf(
            Portal(500f, 100f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f)
    )
}

// FASE 4 - MUNDO NORMAL
fun criarFase4(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            // LIMITES EXTERNOS
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // PRIMEIRO CORREDOR
            // A abertura no meio será ocupada pela porta.
            Parede(160f, 100f, 20f, 60f),
            Parede(160f, 220f, 20f, 60f),

            // SEGUNDO CORREDOR
            Parede(180f, 280f, 180f, 20f),

            // TERCEIRO CORREDOR
            Parede(360f, 120f, 20f, 160f),

            // QUADRADO DO PORTAL
            Parede(420f, 340f, 120f, 20f),
            Parede(420f, 340f, 20f, 40f),
            Parede(420f, 460f, 20f, 40f),
            Parede(420f, 480f, 120f, 20f),
            Parede(520f, 340f, 20f, 160f)
        ),

        // DOIS BURACOS
        buracos = listOf(
            Buraco(240f, 150f, 18f),
            Buraco(320f, 420f, 18f)
        ),

        // PORTAL
        portais = listOf(
            Portal(480f, 420f, 24f, 2)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        // PORTA INICIALMENTE APONTADA PARA A DIREITA
        portas = listOf(
            Porta(
                x = 160f,
                y = 160f,
                largura = 20f,
                altura = 60f,
                direcaoInicial = 0f
            )
        )
    )
}

// FASE 4 - DIMENSÃO INVERTIDA
fun criarFase4Invertida(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            Parede(160f, 180f, 20f, 300f),
            Parede(180f, 180f, 180f, 20f),
            Parede(360f, 180f, 20f, 200f),
            Parede(360f, 380f, 140f, 20f)
        ),

        buracos = listOf(
            Buraco(260f, 120f, 18f),
            Buraco(460f, 460f, 18f)
        ),

        portais = emptyList(),

        saida = Saida(0f, 0f, 0f, 0f)
    )
}

// FUNÇÃO AUXILIAR PARA OS LIMITES DO MAPA
private fun paredesBase(vararg internas: Parede): List<Parede> {
    return listOf(
        Parede(40f, 40f, 520f, 20f),
        Parede(40f, 540f, 520f, 20f),
        Parede(40f, 40f, 20f, 520f),
        Parede(540f, 40f, 20f, 520f)
    ) + internas
}

// FASE 5 - UMA PORTA
fun criarFase5(): GameMap {
    return GameMap(
        bola = Bola(80f, 130f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Separação entre primeiro e segundo corredor
            // A abertura fica à direita
            Parede(60f, 200f, 380f, 20f),

            // Separação entre segundo e terceiro corredor
            // A abertura fica à esquerda
            Parede(160f, 360f, 380f, 20f)
        ),

        buracos = emptyList(),

        portais = listOf(
            Portal(500f, 480f, 24f, 0)
        ),

        saida = Saida(480f, 440f, 40f, 40f),

        portas = listOf(
            // Porta grande no primeiro corredor
            Porta(
                x = 280f,
                y = 70f,
                largura = 24f,
                altura = 120f,
                direcaoInicial = 0f
            )
        )
    )
}

// FASE 6 - DUAS PORTAS




fun criarFase6(): GameMap {
    return GameMap(
        bola = Bola(80f, 130f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Primeira parede divisória
            // A passagem fica à direita
            Parede(60f, 220f, 300f, 20f),

            // Segunda parede divisória
            // A passagem fica à esquerda
            Parede(240f, 400f, 300f, 20f)
        ),

        buracos = emptyList(),

        portais = listOf(
            Portal(500f, 480f, 24f, 0)
        ),

        saida = Saida(480f, 440f, 40f, 40f),

        portas = listOf(
            // Primeira porta no primeiro corredor
            Porta(
                x = 360f,
                y = 70f,
                largura = 24f,
                altura = 120f,
                direcaoInicial = 0f
            ),

            // Segunda porta no segundo corredor
            Porta(
                x = 220f,
                y = 250f,
                largura = 24f,
                altura = 120f,
                direcaoInicial = 180f
            )
        )
    )
}


// FASE 7 - PORTAS EM DIREÇÕES DIFERENTES

fun criarFase7(): GameMap {
    return GameMap(
        bola = Bola(80f, 130f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Primeira parede divisória
            Parede(60f, 220f, 300f, 20f),

            // Segunda parede divisória
            Parede(240f, 400f, 300f, 20f)
        ),

        buracos = emptyList(),

        portais = listOf(
            // Portal no terceiro corredor
            Portal(490f, 480f, 24f, 1)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = listOf(
            // Primeira porta
            Porta(360f, 70f, 24f, 120f, 0f),

            // Segunda porta
            Porta(220f, 250f, 24f, 120f, 180f),

            // Terceira porta próxima ao portal final
            Porta(440f, 430f, 20f, 100f, 90f)
        )
    )
}


// FASE 8 - TRÊS PORTAS

fun criarFase8(): GameMap {
    return GameMap(
        bola = Bola(80f, 130f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Primeira divisão
            Parede(60f, 220f, 300f, 20f),

            // Segunda divisão
            Parede(240f, 400f, 300f, 20f),

            // Paredes complementares
            Parede(420f, 100f, 20f, 120f),
            Parede(160f, 420f, 20f, 100f)
        ),

        buracos = listOf(
            // Entrada para o mundo invertido
            Buraco(100f, 480f, 24f)
        ),

        portais = listOf(
            // Saída do mundo real
            Portal(490f, 480f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = listOf(
            // Primeira porta
            Porta(360f, 70f, 24f, 120f, 0f),

            // Segunda porta
            Porta(220f, 250f, 24f, 120f, 180f)
        )
    )
}

fun criarFase8Invertida(): GameMap {
    return GameMap(
        bola = Bola(80f, 480f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Primeira divisão
            Parede(240f, 220f, 300f, 20f),

            // Segunda divisão
            Parede(60f, 400f, 300f, 20f)

        ),

        buracos = listOf(
            // Retorno para a entrada do mundo real
            Buraco(100f, 480f, 24f)
        ),

        portais = listOf(
            // Saída final
            Portal(490f, 100f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = listOf(
            // Primeira porta: seta invertida
            Porta(220f, 70f, 24f, 120f, 0f),

            // Segunda porta: seta invertida
            Porta(360f, 250f, 24f, 120f, 180f)
        )
    )
}


// FASE 9 - QUATRO PORTAS


fun criarFase9(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Divisões dos quatro corredores
            Parede(60f, 170f, 380f, 20f),
            Parede(160f, 300f, 380f, 20f),
            Parede(60f, 400f, 380f, 20f)
        ),

        buracos = listOf(
            Buraco(480f, 100f, 24f),
            Buraco(100f, 480f, 24f)
        ),

        portais = listOf(
            Portal(480f, 500f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = listOf(
            Porta(280f, 450f, 24f, 100f, 0f)
        )
    )
}


fun criarFase9Invertida(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Divisões dos quatro corredores
            Parede(200f, 170f, 340f, 20f),
            Parede(60f, 300f, 380f, 20f),
            Parede(200f, 430f, 340f, 20f)
        ),

        // Mesmas posições do mundo real
        buracos = listOf(
            Buraco(480f, 100f, 24f),
            Buraco(100f, 480f, 24f)
        ),

        portais = emptyList(),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = emptyList()
    )
}


// FASE 10 - DESAFIO FINAL

fun criarFase10(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Divisões dos quatro corredores
            Parede(60f, 170f, 380f, 20f),
            Parede(160f, 300f, 380f, 20f),
            Parede(60f, 400f, 380f, 20f)
        ),

        buracos = listOf(
            Buraco(480f, 100f, 24f)
        ),

        portais = listOf(
            Portal(480f, 500f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = listOf(
            Porta(250f, 50f, 24f, 110f, 0f),
            Porta(300f, 190f, 24f, 100f, 270f),
            Porta(250f, 420f, 24f, 110f, 0f)
        )
    )
}




fun criarFase10Invertida(): GameMap {
    return GameMap(
        bola = Bola(80f, 100f, 16f),

        paredes = listOf(
            // Bordas externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Divisões dos corredores
            Parede(200f, 170f, 340f, 20f),
            Parede(60f, 300f, 380f, 20f),
            Parede(200f, 430f, 340f, 20f)
        ),

        buracos = listOf(
            Buraco(480f, 100f, 24f),
            Buraco(110f, 480f, 24f)
        ),

        portais = emptyList(),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = emptyList()
    )
}

fun criarFase11(): GameMap {
    return GameMap(
        bola = Bola(100f, 90f, 16f),

        paredes = listOf(
            // Paredes externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Corredores em zigue-zague
            Parede(60f, 150f, 400f, 20f),
            Parede(140f, 280f, 400f, 20f),
            Parede(60f, 410f, 400f, 20f)
        ),

        buracos = emptyList(),

        portais = listOf(
            Portal(500f, 490f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = emptyList(),

        bolinhas = listOf(
            BolinhaColetavel(300f, 100f),
            BolinhaColetavel(100f, 220f),
            BolinhaColetavel(500f, 350f)
        )
    )
}

fun criarFase12(): GameMap {
    return GameMap(
        bola = Bola(90f, 100f, 16f),

        paredes = listOf(
            // Paredes externas
            Parede(40f, 40f, 520f, 20f),
            Parede(40f, 540f, 520f, 20f),
            Parede(40f, 40f, 20f, 520f),
            Parede(540f, 40f, 20f, 520f),

            // Divisórias verticais
            Parede(180f, 60f, 20f, 360f),
            Parede(360f, 180f, 20f, 360f)
        ),

        buracos = emptyList(),

        portais = listOf(
            Portal(490f, 100f, 24f, 0)
        ),

        saida = Saida(0f, 0f, 0f, 0f),

        portas = emptyList(),

        bolinhas = listOf(
            BolinhaColetavel(100f, 250f),
            BolinhaColetavel(120f, 460f),
            BolinhaColetavel(270f, 330f),
            BolinhaColetavel(450f, 250f),
            BolinhaColetavel(450f, 460f)
        )
    )
}
