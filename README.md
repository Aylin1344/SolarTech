
# SolarTech – Sistema de Gestión de Cotizaciones

## Descripción

SolarTech es una aplicación de escritorio desarrollada en Java que permite gestionar, buscar, organizar y analizar cotizaciones de sistemas solares.

El proyecto aplica estructuras de datos y algoritmos para optimizar el procesamiento de información y facilitar la generación de reportes.

## Funcionalidades

- Inicio de sesión de usuarios.
- Importación de cotizaciones desde archivos CSV.
- Búsqueda por código, cliente, fecha y asesor.
- Filtrado de información mediante múltiples criterios.
- Ordenamiento de cotizaciones por importe.
- Gestión de cotizaciones pendientes.
- Historial de operaciones.
- Generación de reportes estadísticos.
- Exportación de resultados en CSV y PDF.

## Tecnologías utilizadas

- Java
- Java Swing
- Programación orientada a objetos (POO)
- Archivos CSV
- Estructuras de datos y algoritmos

## Estructuras de datos implementadas

| Estructura | Aplicación |
|---|---|
| Lista enlazada simple | Almacenamiento de cotizaciones |
| Pila LIFO | Historial de operaciones y filtros |
| Cola FIFO | Atención de cotizaciones pendientes |
| Árbol binario BST | Búsqueda rápida por código |

## Algoritmos implementados

- Búsqueda lineal.
- Búsqueda mediante árbol BST.
- Ordenamiento burbuja.
- Filtrado multicriterio.
- Contadores y acumuladores.

## Organización del proyecto

- `estructura/`: Estructuras de datos y algoritmos.
- `modelo/`: Clases y entidades del sistema.
- `util/`: Funciones auxiliares y procesamiento de archivos.
- `vista/`: Interfaces gráficas desarrolladas con Java Swing.

## Requisitos del sistema

- Java Development Kit (JDK) 23.
- Apache NetBeans IDE compatible con Java 23.
- Apache Ant.
- Git (opcional).

El proyecto no requiere librerías externas adicionales según su configuración de compilación.

## Instalación y ejecución

### Opción 1: Ejecutar desde NetBeans

1. Descargar o clonar el repositorio:

   ```bash
   git clone https://github.com/Aylin1344/SolarTech.git
   ```

2. Abrir Apache NetBeans.
3. Seleccionar File > Open Project.
4. Seleccionar la carpeta SolarTech.
5. Verificar que el proyecto utilice JDK 23.
6. Mantener el archivo cotizaciones.csv en la raíz del proyecto.
7. Seleccionar Clean and Build Project.
8. Ejecutar el proyecto presionando F6.

La clase principal del sistema es `vista.FrmLogin`.

### Opción 2: Ejecutar desde la terminal

Con Java 23 y Apache Ant instalados, ingresar a la carpeta del proyecto y ejecutar:

```bash
ant clean jar
```

Posteriormente:

```bash
java -jar dist/SistemaSolarTech.jar
```

## Configuración técnica

| Componente | Detalle |
|---|---|
| Lenguaje | Java 23 |
| Interfaz gráfica | Java Swing |
| Compilación | Apache Ant |
| IDE | Apache NetBeans |
| Clase principal | vista.FrmLogin |
| Archivo ejecutable | SistemaSolarTech.jar |
| Codificación | UTF-8 |
| Almacenamiento | Archivo CSV |

## Contexto académico

Proyecto desarrollado en el curso de Análisis y Diseño de Algoritmos de la carrera de Ingeniería de Sistemas e Informática de la Universidad Tecnológica del Perú (UTP).

## Desarrolladora participante

Aylin Elizabeth Condor Mendez

2026
