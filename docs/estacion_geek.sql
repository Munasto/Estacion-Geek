-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 15-12-2026 a las 22:59:19
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `estacion_geek`
--
CREATE DATABASE IF NOT EXISTS `estacion_geek` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `estacion_geek`;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `acceso_anticipado`
--

CREATE TABLE `acceso_anticipado` (
  `codigo` varchar(10) NOT NULL,
  `porcentaje_avance` tinyint(4) NOT NULL,
  `meses_lanzamiento` tinyint(4) NOT NULL
) ;

--
-- Volcado de datos para la tabla `acceso_anticipado`
--

INSERT INTO `acceso_anticipado` (`codigo`, `porcentaje_avance`, `meses_lanzamiento`) VALUES
('AA-0007', 40, 12);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `estudio`
--

CREATE TABLE `estudio` (
  `codigo_estudio` varchar(8) NOT NULL,
  `nombre` varchar(60) NOT NULL,
  `pais` varchar(40) NOT NULL,
  `correo` varchar(100) NOT NULL,
  `anio_fundacion` smallint(6) NOT NULL
) ;

--
-- Volcado de datos para la tabla `estudio`
--

INSERT INTO `estudio` (`codigo_estudio`, `nombre`, `pais`, `correo`, `anio_fundacion`) VALUES
('EST-0001', 'SEGA - Creative Assembly', 'Japon', 'SEGA@support.test', 2012),
('EST-0002', 'Nebula Games', 'Argentina', 'hola@nebulagames.test', 2018);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `expansion_dlc`
--

CREATE TABLE `expansion_dlc` (
  `codigo` varchar(10) NOT NULL,
  `tipo_contenido` enum('Historia','Personajes','Mapas','Cosméticos') NOT NULL,
  `horas_contenido` smallint(6) NOT NULL
) ;

--
-- Volcado de datos para la tabla `expansion_dlc`
--

INSERT INTO `expansion_dlc` (`codigo`, `tipo_contenido`, `horas_contenido`) VALUES
('DLC-0042', 'Cosméticos', 5);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `juego_completo`
--

CREATE TABLE `juego_completo` (
  `codigo` varchar(10) NOT NULL,
  `clasificacion` enum('Todo público','+12','+16','+18') NOT NULL,
  `modo_juego` enum('Un jugador','Multijugador','Cooperativo') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `juego_completo`
--

INSERT INTO `juego_completo` (`codigo`, `clasificacion`, `modo_juego`) VALUES
('JG-00123', '+16', 'Multijugador');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `producto`
--

CREATE TABLE `producto` (
  `codigo` varchar(10) NOT NULL,
  `tipo` enum('JUEGO','DLC','ACCESO_ANTICIPADO') NOT NULL,
  `titulo` varchar(80) NOT NULL,
  `genero` enum('Acción','Aventura','RPG','Estrategia','Deportes','Simulación','Terror','Puzles') NOT NULL,
  `anio_lanzamiento` smallint(6) NOT NULL,
  `precio_base` decimal(6,2) NOT NULL,
  `tamanio_gb` decimal(5,1) NOT NULL,
  `estado` enum('En revisión','Aprobado','Publicado','Retirado') NOT NULL DEFAULT 'En revisión',
  `codigo_estudio` varchar(8) NOT NULL
) ;

--
-- Volcado de datos para la tabla `producto`
--

INSERT INTO `producto` (`codigo`, `tipo`, `titulo`, `genero`, `anio_lanzamiento`, `precio_base`, `tamanio_gb`, `estado`, `codigo_estudio`) VALUES
('AA-0007', 'ACCESO_ANTICIPADO', 'Sonic Adventure 3', 'Aventura', 2026, 20.00, 8.3, 'En revisión', 'EST-0002'),
('DLC-0042', 'DLC', 'SHOGUN 2 - Otomo Clan Pack', 'Estrategia', 2015, 10.00, 2.0, 'Aprobado', 'EST-0001'),
('JG-00123', 'JUEGO', 'Total War: Shogun 2', 'Estrategia', 2013, 30.00, 45.5, 'Publicado', 'EST-0001');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `acceso_anticipado`
--
ALTER TABLE `acceso_anticipado`
  ADD PRIMARY KEY (`codigo`);

--
-- Indices de la tabla `estudio`
--
ALTER TABLE `estudio`
  ADD PRIMARY KEY (`codigo_estudio`),
  ADD UNIQUE KEY `nombre` (`nombre`);

--
-- Indices de la tabla `expansion_dlc`
--
ALTER TABLE `expansion_dlc`
  ADD PRIMARY KEY (`codigo`);

--
-- Indices de la tabla `juego_completo`
--
ALTER TABLE `juego_completo`
  ADD PRIMARY KEY (`codigo`);

--
-- Indices de la tabla `producto`
--
ALTER TABLE `producto`
  ADD PRIMARY KEY (`codigo`),
  ADD KEY `codigo_estudio` (`codigo_estudio`);

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `acceso_anticipado`
--
ALTER TABLE `acceso_anticipado`
  ADD CONSTRAINT `acceso_anticipado_ibfk_1` FOREIGN KEY (`codigo`) REFERENCES `producto` (`codigo`) ON DELETE CASCADE;

--
-- Filtros para la tabla `expansion_dlc`
--
ALTER TABLE `expansion_dlc`
  ADD CONSTRAINT `expansion_dlc_ibfk_1` FOREIGN KEY (`codigo`) REFERENCES `producto` (`codigo`) ON DELETE CASCADE;

--
-- Filtros para la tabla `juego_completo`
--
ALTER TABLE `juego_completo`
  ADD CONSTRAINT `juego_completo_ibfk_1` FOREIGN KEY (`codigo`) REFERENCES `producto` (`codigo`) ON DELETE CASCADE;

--
-- Filtros para la tabla `producto`
--
ALTER TABLE `producto`
  ADD CONSTRAINT `producto_ibfk_1` FOREIGN KEY (`codigo_estudio`) REFERENCES `estudio` (`codigo_estudio`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
