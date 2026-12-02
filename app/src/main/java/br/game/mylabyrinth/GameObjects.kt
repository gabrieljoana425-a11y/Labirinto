package br.game.mylabyrinth

data class Bola(
    var x: Float,
    var y: Float,
    val raio: Float,
    var velocidadeX: Float = 0f,
    var velocidadeY: Float = 0f


)

data class Parede(
    val x: Float,
    val y: Float,
    val largura: Float,
    val altura: Float
)

data class Buraco(
    val x: Float,
    val y: Float,
    val raio: Float
)

data class Portal(
    val x: Float,
    val y: Float,
    val raio: Float,
    val destino: Int
)

data class Saida(
    val x: Float,
    val y: Float,
    val largura: Float,
    val altura: Float
)

data class Porta(
    val x: Float,
    val y: Float,
    val largura: Float,
    val altura: Float,
    val direcaoInicial: Float = 0f
)

data class BolinhaColetavel(
    val x: Float,
    val y: Float,
    val raio: Float = 20f
)