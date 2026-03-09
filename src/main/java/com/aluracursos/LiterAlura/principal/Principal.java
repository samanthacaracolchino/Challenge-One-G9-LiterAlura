package com.aluracursos.LiterAlura.principal;

import com.aluracursos.LiterAlura.model.Autor;
import com.aluracursos.LiterAlura.model.Datos;
import com.aluracursos.LiterAlura.model.DatosLibro;
import com.aluracursos.LiterAlura.model.Libro;
import com.aluracursos.LiterAlura.repository.AutorRepository;
import com.aluracursos.LiterAlura.repository.LibroRepository;
import com.aluracursos.LiterAlura.service.ConsumoAPI;
import com.aluracursos.LiterAlura.service.ConvierteDatos;
//import com.aluracursos.LiterAlura.service.LibroService;


import java.util.*;
import java.util.stream.Collectors;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConvierteDatos conversor = new ConvierteDatos();
    private String json;
    private LibroRepository libroRepositorio;
    private AutorRepository autorRepositorio;

    public Principal(LibroRepository libroRepositorio,
                     AutorRepository autorRepositorio) {
        this.libroRepositorio = libroRepositorio;
        this.autorRepositorio = autorRepositorio;
    }

    public void muestraElMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("""
                    *******************BIENVENIDOS A LITERALURA*******************
                    1 - Buscar libro por título y guardarlo
                    2 - Mostrar libros disponibles
                    3 - Mostrar autores disponibles
                    4 - Mostrar autores vivos por año
                    5 - Mostrar libros por idioma
                    6 - Top libros más descargados
                    7 - Consulta por título 
                    
                    0 - Salir
                    **************************************************************
                    """);
            try {
                opcion = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Opción inválida, ingresa un número.");
                continue;
            }

            switch (opcion) {
                case 1:
                    buscarLibroPorTitulo();
                    break;
                case 2:
                    mostrarLibrosBuscados();
                    break;
                case 3:
                    mostrarAutoresBuscados();
                    break;
                case 4:
                    autoresVivos();
                    break;
                case 5:
                    mostrarLibrosBuscadosPorIdioma();
                    break;
                case 6:
                    librosMasDescargados();
                    break;
                case 7:
                    consultaRapidaLibro();
                    break;

                case 0:
                    System.out.println("Cerrando...");
                    break;

                default:
                    System.out.println("Opción inválida");
            }

        }
    }

    private DatosLibro getDatosLibro(){
        System.out.println("¿Cuál libro busca?");
        var nombreLibro = teclado.nextLine();
        var json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + nombreLibro.replace(" ", "+"));
        Datos respuesta = conversor.obtenerDatos(json, Datos.class);

        if (respuesta.resultados().isEmpty()){
            System.out.println("Libro no disponible");
            return null;
        }
        return respuesta.resultados().get(0);
    }

    private void buscarLibroPorTitulo() {
        DatosLibro datosLibro = getDatosLibro();
        if (datosLibro == null){
            return;
        }
        Libro libro = new Libro(datosLibro);
        libroRepositorio.save(libro);
        System.out.println("Libro localizado");
        mostrarLibroEnConsola(libro);
    }

    public void mostrarLibroEnConsola(Libro libro){
        System.out.println("""
                ----------------------------LIBRO----------------------------
                Título: %s
                Autor: %s
                Idioma: %s
                Número de descargas: %.0f
                -------------------------------------------------------------
                """.formatted(
                libro.getTitulo(),
                libro.getAutores().stream()
                        .map(Autor::getNombre)
                        .collect(Collectors.joining(", ")),
                libro.getIdiomas(),
                libro.getNumeroDeDescargas()
        ));
    }

    private void mostrarLibrosBuscados() {
        List<Libro> libros = libroRepositorio.findAll();

        if (libros.isEmpty()){
            System.out.println("No hay libros disponibles");
            return;
        }

        libros.forEach(this::mostrarLibroEnConsola);
    }

    private void mostrarAutoresBuscados() {
        List<Autor> autores = autorRepositorio.findAll();

        if (autores.isEmpty()){
            System.out.println("No hay autores registrados");
            return;
        }
        autores.forEach(this::mostrarAutorEnConsola);
    }

    public void mostrarAutorEnConsola(Autor autor){
        System.out.println("""
                ----------------------------AUTOR----------------------------
                Nombre: %s
                Fecha de nacimiento: %s
                Fecha de fallecimiento: %s
                Libros: %s
                -------------------------------------------------------------
                """.formatted(
                autor.getNombre(),
                autor.getFechaDeNacimiento(),
                autor.getFechaDeFallecimiento(),
                autor.getLibro() != null ? autor.getLibro().getTitulo() : "Sin libros disponibles"
        ));
    }


    private void autoresVivos() {
        System.out.println("Ingresa el año:");
        int fecha = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autores = autorRepositorio
                .findByFechaDeNacimientoLessThanEqualAndFechaDeFallecimientoGreaterThanEqual(fecha, fecha);

        if (autores.isEmpty()){
            System.out.println("No hay autores registrados de ese año");
            return;
        }
        autores.forEach(this::mostrarAutorEnConsola);
    }

    private void mostrarLibrosBuscadosPorIdioma() {
        System.out.println("""
                Ingresa la clave del idioma que buscas
                es -> español
                pt -> portugués
                fr -> francés
                it -> italiano
                en -> inglés
                """);
        String idioma = teclado.nextLine().toLowerCase();
        List<Libro> libros = libroRepositorio.buscarPorIdioma(idioma);
        if (libros.isEmpty()){
            System.out.println("No hay libros disponibles en ese idioma");
            return;
        }
        libros.forEach(this::mostrarLibroEnConsola);
    }

    private void librosMasDescargados() {
        System.out.println("Top libros más descargados");
        List<Libro> topLibros = libroRepositorio.findTop5ByOrderByNumeroDeDescargasDesc();
        if (topLibros.isEmpty()){
            System.out.println("No hay libros disponibles");
            return;
        }
        topLibros.forEach(this::mostrarLibroEnConsola);
    }

    private void consultaRapidaLibro() {
        System.out.println("¿Cuál libro busca?");
        var tituloLibro = teclado.nextLine();
        json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + tituloLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);
        Optional<DatosLibro> libroBuscado = datosBusqueda.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                .findFirst();
        if (libroBuscado.isPresent()) {
            System.out.println("Libro localizado ");
            System.out.println(libroBuscado.get());
        } else {
            System.out.println("Libro no disponible");
        }
    }

}
