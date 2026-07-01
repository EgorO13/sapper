import java.util.Scanner
import kotlin.random.Random

const val HOW_MANY_MINES = "How many mines do you want on the field? "
const val CONGRATULATION = "Congratulations! You found all the mines!"
const val SET = "Set/unset mine marks or claim a cell as free: "
const val FAIL = "You stepped on a mine and failed!"
const val ERROR = "There is a number here!"

enum class Type {
    MINE, SAFE
}

class Cell {
    var type: Type = Type.SAFE
    var symbol: Char = '/'
    var view: Char = '.'
}

class Field(private val sizeX: Int, private val sizeY: Int) {
    private val gameField = MutableList(sizeY) { MutableList(sizeX) { Cell() } }

    private fun openAll(x : Int, y : Int) {
        val st = mutableListOf<Pair<Int, Int>>()
        st.add(Pair(x, y))
        while (!st.isEmpty()) {
            val p = st.removeAt(st.size - 1)
            gameField[p.second][p.first].view = gameField[p.second][p.first].symbol
            if (gameField[p.second][p.first].view != '/') continue
            for (i in (p.second-1)..(p.second+1)) {
                for (j in (p.first-1)..(p.first+1)) {
                    if (i < sizeY && j < sizeX && i >= 0 && j >= 0) {
                        if (gameField[i][j].symbol != 'X') {
                            if (gameField[i][j].symbol != '/') gameField[i][j].view = gameField[i][j].symbol
                            else if (gameField[i][j].view == '.' || gameField[i][j].view == '*') st.add(j to i)
                        }
                    }
                }
            }
        }
    }

    fun openCell(x : Int, y : Int) : Boolean {
        if (gameField[y][x].type == Type.MINE) {
            for (y in 0 until sizeY) {
                for (x in 0 until sizeX) {
                    if (gameField[y][x].type == Type.MINE) gameField[y][x].view = 'X'
                }
            }
            return false
        }
        if (gameField[y][x].symbol == '/') openAll(x, y)
        gameField[y][x].view = gameField[y][x].symbol
        return true
    }

    fun markCell(x : Int, y : Int) : Boolean {
        if (gameField[y][x].view != '.' && gameField[y][x].view != '*') return false
        when (gameField[y][x].view) {
            '.' -> gameField[y][x].view = '*'
            else -> gameField[y][x].view = '.'
        }
        return true
    }

    fun isEndOfSafe() : Boolean {
        for (y in 0 until sizeY) {
            for (x in 0 until sizeX) {
                if (gameField[y][x].type == Type.SAFE && gameField[y][x].view == '.') return false
            }
        }
        return true
    }

    fun isEndOfFlag() : Boolean {
        for (y in 0 until sizeY) {
            for (x in 0 until sizeX) {
                if (gameField[y][x].type == Type.SAFE && gameField[y][x].view == '*') return false
                if (gameField[y][x].type == Type.MINE && gameField[y][x].view != '*') return false
            }
        }
        return true
    }
    
    fun addMinesInField(mines: Int): Boolean {
        if (mines > sizeX * sizeY) return false
        var count = mines
        while (count > 0) {
            val x = Random.nextInt(0, sizeX)
            val y = Random.nextInt(0, sizeY)
            
            if (gameField[y][x].type != Type.MINE) {
                gameField[y][x].type = Type.MINE
                gameField[y][x].symbol = 'X'
                count--
                
                for (i in (y - 1)..(y + 1)) {
                    for (j in (x - 1)..(x + 1)) {
                        if (i in 0 until sizeY && j in 0 until sizeX) {
                            val neighbor = gameField[i][j]
                            if (neighbor.type == Type.SAFE) {
                                if (neighbor.symbol == '/') {
                                    neighbor.symbol = '1'
                                } else {
                                    neighbor.symbol++
                                }
                            }
                        }
                    }
                }
            }
        }
        return true
    }

    fun printField() {
        println(" │123456789│\n—│—————————│")
        for (y in 0 until sizeY) {
            print("${y + 1}|")
            for (x in 0 until sizeX) {
                print(gameField[y][x].view)
            }
            println("|")
        }
        println("—│—————————│")
    }
}

class Controller {
    var f : Field
    var isRun : Boolean
    constructor(_x : Int, _y : Int) {
        f = Field(_x, _y)
        isRun = false
    }

    fun run () {
        val scanner = Scanner(System.`in`)
        isRun = true
        print(HOW_MANY_MINES)
        val mines = scanner.nextInt()
        f.addMinesInField(mines)
        f.printField()
        
        while (isRun) {
            print(SET)
            val x = scanner.nextInt() - 1
            val y = scanner.nextInt() - 1
            val str = scanner.next()
            if (str == "mine") {
                if (!f.markCell(x, y)) {
                    println(ERROR)
                    continue
                }
                if (f.isEndOfFlag() || f.isEndOfSafe()) {
                    isRun = false
                }
            }    
            else {
                if(!f.openCell(x, y)) {
                    f.printField()
                    println(FAIL)
                    isRun = false
                    return
                }
                if (f.isEndOfSafe()) {
                    isRun = false
                }
            }
            f.printField()
        }
        println(CONGRATULATION)
    }
}

fun main() {
    val sizeX = 9
    val sizeY = 9
    val game = Controller(sizeX, sizeY)
    game.run()
}
