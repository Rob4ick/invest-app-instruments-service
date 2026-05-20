package me.robert.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.ApplicationConfig
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init(config: ApplicationConfig): Database? {
        val url = config.propertyOrNull("database.url")?.getString()?.trim()
        val user = config.propertyOrNull("database.user")?.getString()?.trim()
        val password = config.propertyOrNull("database.password")?.getString()?.trim()

        if (url.isNullOrEmpty() || user.isNullOrEmpty() || password.isNullOrEmpty()) {
            return null
        }

        val hikariConfig = HikariConfig().apply {
            jdbcUrl = url
            username = user
            this.password = password
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        }

        return Database.connect(HikariDataSource(hikariConfig))
    }

    // Изменяем на vararg
    fun autoMigrateIfEnabled(config: ApplicationConfig, database: Database, vararg tables: Table) {
        val autoMigrate = config.propertyOrNull("database.autoMigrate")?.getString()?.toBoolean() ?: false
        if (!autoMigrate) return

        transaction(database) {
            SchemaUtils.createMissingTablesAndColumns(*tables)
        }
    }
}