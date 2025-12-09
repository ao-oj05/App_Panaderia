// build.gradle.kts (Nivel de Proyecto/Root)

plugins {
    // Mantener la versión compatible del Android Gradle Plugin (AGP)
    id("com.android.application") version "8.13.1" apply false

    // 🟢 CORRECCIÓN 1: Usar la versión estable de Kotlin que ya tenías
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false

    // 🟢 CORRECCIÓN 2: Usar la versión estable de KSP compatible con Kotlin 1.9.20
    id("com.google.devtools.ksp") version "1.9.20-1.0.14" apply false

    // 🟢 CORRECCIÓN 3: ELIMINAR el plugin de Compose Compiler del bloque de plugins.
    // En Kotlin 1.x, la versión del compilador Compose se define en el módulo con 'composeOptions'.
    // id("org.jetbrains.kotlin.plugin.compose") ya no debe estar aquí.

    // Mantener el plugin de Google Services
    id("com.google.gms.google-services") version "4.4.2" apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.buildDir)
}