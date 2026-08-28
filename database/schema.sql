-- Esquema real de la base de datos de Huellario (Room), exportado desde
-- app/schemas/pe.appmobile.huellario.data.AppDatabase/1.json

CREATE TABLE IF NOT EXISTS `perfil` (`id` INTEGER NOT NULL, `alias` TEXT NOT NULL, `avatarId` INTEGER NOT NULL, PRIMARY KEY(`id`));

CREATE TABLE IF NOT EXISTS `sendero` (`id` TEXT NOT NULL, `nombre` TEXT NOT NULL, `habitat` TEXT NOT NULL, `orden` INTEGER NOT NULL, PRIMARY KEY(`id`));

CREATE TABLE IF NOT EXISTS `especie` (`id` TEXT NOT NULL, `nombreComun` TEXT NOT NULL, `nombreCientifico` TEXT NOT NULL, `senderoId` TEXT NOT NULL, `tamano` TEXT NOT NULL, `colorDominante` TEXT NOT NULL, `donde` TEXT NOT NULL, `conducta` TEXT NOT NULL, `epocasDisponiblesCsv` TEXT NOT NULL, `grupo` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`senderoId`) REFERENCES `sendero`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE );
CREATE INDEX IF NOT EXISTS `index_especie_senderoId` ON `especie` (`senderoId`);

CREATE TABLE IF NOT EXISTS `registro_huellario` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `especieId` TEXT NOT NULL, `senderoId` TEXT NOT NULL, `fecha` INTEGER NOT NULL, `confirmado` INTEGER NOT NULL, FOREIGN KEY(`especieId`) REFERENCES `especie`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`senderoId`) REFERENCES `sendero`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE );
CREATE INDEX IF NOT EXISTS `index_registro_huellario_especieId` ON `registro_huellario` (`especieId`);
CREATE INDEX IF NOT EXISTS `index_registro_huellario_senderoId` ON `registro_huellario` (`senderoId`);

CREATE TABLE IF NOT EXISTS `caracteristica_observada` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `registroId` INTEGER NOT NULL, `tamanoObservado` TEXT, `colorObservado` TEXT, `dondeObservado` TEXT, `conductaObservada` TEXT, `candidatosMostrados` INTEGER NOT NULL, FOREIGN KEY(`registroId`) REFERENCES `registro_huellario`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE );
CREATE INDEX IF NOT EXISTS `index_caracteristica_observada_registroId` ON `caracteristica_observada` (`registroId`);

CREATE TABLE IF NOT EXISTS `insignia` (`id` TEXT NOT NULL, `nombre` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `fechaObtenida` INTEGER, PRIMARY KEY(`id`));

CREATE TABLE IF NOT EXISTS `racha` (`id` INTEGER NOT NULL, `diasConsecutivos` INTEGER NOT NULL, `ultimaFechaActividad` INTEGER NOT NULL, PRIMARY KEY(`id`));

CREATE TABLE IF NOT EXISTS `repaso_pendiente` (`itemId` TEXT NOT NULL, `fechaUltimoFallo` INTEGER NOT NULL, `intervaloDias` INTEGER NOT NULL, `proximaRevision` INTEGER NOT NULL, PRIMARY KEY(`itemId`));
