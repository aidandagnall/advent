plugins {
    kotlin("jvm") version "2.2.21"
    application
}

version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(kotlin("reflect"))
    implementation("tools.aqua:z3-turnkey:4.12.2")

    testImplementation(kotlin("test"))
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

application {
    mainClass = "util.Runner"
}

tasks.register<JavaExec>("runLatest") {
    group = "advent"
    description = "Run the latest day"
    mainClass = "util.RunLatest"
    classpath = sourceSets.main.get().runtimeClasspath
}

tasks.register<JavaExec>("runMonth") {
    group = "advent"
    description = "Run the entire month"
    mainClass = "util.RunMonth"
    classpath = sourceSets.main.get().runtimeClasspath
}

(1..12).forEach {
    val padded = "%02d".format(it)
    tasks.register<JavaExec>(padded) {
        group = "advent.days"
        mainClass = "util.RunDay"
        description = "Run day $it"
        classpath = sourceSets.main.get().runtimeClasspath
        args = listOf("$it")
    }

    tasks.register<Test>("test$padded") {
        group = "advent.tests"
        description = "Run tests for day $it"

        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath

        filter {
            includeTestsMatching("*Day${padded}Test")
        }
    }
}

tasks.register("newDay") {
    group = "advent"
    description = "Create implementation, test, and test input files for a new day"
    doLast {
        val dayNumber =
            File(projectDir, "/src/main/kotlin/days/")
                .walkTopDown()
                .filter { it.nameWithoutExtension.length == 5 }
                .map {
                    it.nameWithoutExtension.removePrefix("Day").toInt()
                }.maxOfOrNull { it + 1 } ?: 1
        val dayString = "%02d".format(dayNumber)
        File(projectDir, "/src/main/kotlin/days/Day$dayString.kt").writeText(
            """
package days

class Day$dayString : Day($dayNumber) {
    override fun part1() = 0
    override fun part2() = 0
}
            """.trimIndent(),
        )

        val testFile = File(projectDir, "/src/test/kotlin/days/Day${dayString}Test.kt")
        testFile.parentFile.mkdirs()
        testFile.writeText(
            """
package days

import kotlin.test.Test
import kotlin.test.assertEquals

class Day${dayString}Test {
    private val day = Day$dayString()

    @Test
    fun testPartOne() {
        assertEquals(0, day.part1())
    }


    @Test
    fun testPartTwo() {
        assertEquals(0, day.part2())
    }
}
            """.trimIndent(),
        )

        val testInputFile = File(projectDir, "/src/test/resources/day$dayString.txt")
        testInputFile.parentFile.mkdirs()
        testInputFile.writeText("")
    }
}