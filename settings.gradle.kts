plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "spaceport-patterns"

val patterns = listOf(
    "strategy",
    "observer",
    "decorator",
    "factory-method",
    "abstract-factory",
    "singleton",
    "command",
    "adapter",
    "facade",
    "template-method",
    "iterator",
    "composite",
    "state",
    "proxy",
    "builder",
    "chain-of-responsibility",
    "bridge",
    "flyweight",
    "interpreter",
    "mediator",
    "memento",
    "prototype",
    "visitor",
    "mvc",
)

patterns.forEach { pattern ->
    listOf("java", "kotlin").forEach { language ->
        include(":$pattern-$language")
        project(":$pattern-$language").projectDir = file("patterns/$pattern/$language")
    }
}
