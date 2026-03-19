package org.delcom.module

import io.ktor.server.application.*
import org.delcom.data.AppDependencies
import org.delcom.data.dependencies
import org.delcom.data.setDependencies

fun Application.setAppDependencies(value: AppDependencies) {
    setDependencies(value)
}

fun Application.appDependencies(): AppDependencies = dependencies()
