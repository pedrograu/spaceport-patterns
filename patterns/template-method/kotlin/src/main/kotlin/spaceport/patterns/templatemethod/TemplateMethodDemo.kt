package spaceport.patterns.templatemethod

fun main() {
    val checklists = listOf(HaulerPreflight(), ProbePreflight())

    checklists.forEach { it.run() }
}
