/*
 * This file is part of mc-protocol-generator, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2023 - 2024 Pasqual K. and contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

plugins {
  id("java")
  id("checkstyle")
  id("application")
  id("com.gradleup.shadow") version "9.6.1"
  id("com.diffplug.spotless") version "8.12.0"
}

group = "dev.derklaro"
version = "1.0-SNAPSHOT"

repositories {
  mavenCentral()
}

dependencies {
  val markdown4j = "1.0"
  implementation("fun.mingshan:markdown4j:$markdown4j")

  val guava = "33.8.0-jre"
  implementation("com.google.guava:guava:$guava")

  val slf4j = "2.0.20"
  implementation("org.slf4j:slf4j-api:$slf4j")

  val logback = "1.6.10"
  runtimeOnly("ch.qos.logback:logback-classic:$logback")

  val jackson = "3.3.0"
  implementation("tools.jackson.core:jackson-databind:$jackson")

  val argparse4j = "0.9.0"
  implementation("net.sourceforge.argparse4j:argparse4j:$argparse4j")

  val reflexion = "2.0.0"
  implementation("dev.derklaro.reflexion:reflexion-core:$reflexion")

  val lombok = "1.18.48"
  compileOnly("org.projectlombok:lombok:$lombok")
  annotationProcessor("org.projectlombok:lombok:$lombok")

  val asm = "9.11.1"
  implementation("org.ow2.asm:asm:$asm")
  implementation("org.ow2.asm:asm-tree:$asm")

  val jbAnnotations = "26.1.0"
  implementation("org.jetbrains:annotations:$jbAnnotations")
}

tasks.withType<JavaCompile>().configureEach {
  sourceCompatibility = JavaVersion.VERSION_25.toString()
  targetCompatibility = JavaVersion.VERSION_25.toString()

  options.encoding = "UTF-8"
  options.isIncremental = true
}

tasks.shadowJar {
  includeEmptyDirs = false
  failOnDuplicateEntries = true
  archiveFileName.set("protocol-generator.jar")

  // include all service definitions and licenses
  filesMatching(listOf("META-INF/services/**", "META-INF/LICENSE", "META-INF/LICENSE.txt", "META-INF/NOTICE")) {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
  }
  mergeServiceFiles()
  append("META-INF/LICENSE")
  append("META-INF/LICENSE.txt")
  append("META-INF/NOTICE")

  // drop unnessacary metadata files
  exclude(
    "META-INF/maven/**",
    "META-INF/proguard/**",
    "META-INF/*.kotlin_module",
    "META-INF/versions/**/OSGI-INF/**",
    "META-INF/services/jakarta.servlet.ServletContainerInitializer"
  )
}

spotless {
  java {
    licenseHeaderFile(rootProject.file("license_header.txt"))
  }
}

tasks.withType<Checkstyle> {
  maxErrors = 0
  maxWarnings = 0
  configFile = rootProject.file("checkstyle.xml")
}

extensions.configure<CheckstyleExtension> {
  toolVersion = "14.5.0"
}

application {
  mainClass.set("dev.derklaro.protocolgenerator.GeneratorEntrypoint")
}
