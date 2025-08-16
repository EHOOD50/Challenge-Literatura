package com.alura.literatura.Principal;

import com.alura.literatura.LibroRepository;
import com.alura.literatura.Model.*;
import com.alura.literatura.Service.ConsumoAPI;
import com.alura.literatura.Service.ConvierteDatos;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {

    private final Scanner teclado = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();
    private final LibroRepository libroRepository;

    public Principal(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public void muestraMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("==========================================");
            System.out.println("       📚  MENÚ PRINCIPAL  📚");
            System.out.println("==========================================");
            System.out.println("1 - Buscar libro por título");
            System.out.println("2 - Listar libros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos en un año");
            System.out.println("5 - Listar libros por idioma");
            System.out.println("0 - Salir");
            System.out.println("==========================================");
            System.out.print("Seleccione una opción (0-5) → "); // cursor listo para escribir

            String entrada = teclado.nextLine().trim();

            // Validar que sea un número entre 0 y 5
            if (!entrada.matches("[0-5]")) {
                System.out.println("❌ Opción inválida. Ingrese un número del 0 al 5.\n");
                continue;
            }

            opcion = Integer.parseInt(entrada);

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibros();
                case 3 -> listarAutores();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("👋 Saliendo de la aplicación...");
            }

            System.out.println();
        }
    }

    private void buscarLibroPorTitulo() {
        try {
            System.out.print("Ingrese el nombre del libro: ");
            String nombreLibro = teclado.nextLine().trim();
            String url = "https://gutendex.com/books/?search=" + nombreLibro.replace(" ", "%20");
            String json = consumoAPI.obtenerDatos(url);

            Datos datos = conversor.obtenerDatos(json, Datos.class);
            if (datos.resultados().isEmpty()) {
                System.out.println("❌ No se encontró el libro.");
                return;
            }

            DatosLibros datosLibro = datos.resultados().get(0);
            Libro libro = new Libro(datosLibro);
            libroRepository.save(libro);

            System.out.println("----------LIBRO---------");
            System.out.println("Título: " + libro.getTitulo());
            System.out.println("Autor(es): " + libro.getAutores());
            System.out.println("Idioma: " + libro.getIdioma());
            System.out.println("Número de Descargas: " + libro.getNumeroDeDescargas());
            System.out.println("------------------------");

        } catch (Exception e) {
            System.out.println("❌ Error al buscar o guardar el libro: " + e.getMessage());
        }
    }

    private void listarLibros() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("❌ No hay libros registrados.");
            return;
        }

        System.out.println("===== LIBROS REGISTRADOS =====");
        for (Libro libro : libros) {
            System.out.println("------------------------------");
            System.out.println("Título: " + libro.getTitulo());
            System.out.println("Autor(es): " + libro.getAutores());
            System.out.println("Idioma: " + libro.getIdioma());
            System.out.println("Número de Descargas: " + libro.getNumeroDeDescargas());
        }
        System.out.println("------------------------------");
    }

    private void listarAutores() {
        List<Libro> libros = libroRepository.findAll();
        Set<Autor> autoresSet = new HashSet<>();
        for (Libro libro : libros) {
            autoresSet.addAll(libro.getAutores());
        }

        if (autoresSet.isEmpty()) {
            System.out.println("❌ No hay autores registrados.");
            return;
        }

        System.out.println("===== AUTORES REGISTRADOS =====");
        int contador = 1;
        for (Autor autor : autoresSet) {
            System.out.printf("%d. %s%n", contador++, autor);
        }
    }

    private void listarAutoresVivos() {
        try {
            System.out.print("Ingrese el año para filtrar autores vivos: ");
            int anio = Integer.parseInt(teclado.nextLine().trim());

            List<Libro> libros = libroRepository.findAll();
            Set<Autor> autoresSet = new HashSet<>();
            for (Libro libro : libros) {
                autoresSet.addAll(libro.getAutores());
            }

            System.out.println("===== AUTORES VIVOS EN " + anio + " =====");
            int contador = 1;
            for (Autor autor : autoresSet) {
                try {
                    int nacimiento = Integer.parseInt(autor.getFechaDeNacimiento());
                    int fallecimiento = autor.getFechaDeFallecimiento() != null &&
                            !autor.getFechaDeFallecimiento().isEmpty() ?
                            Integer.parseInt(autor.getFechaDeFallecimiento()) : Integer.MAX_VALUE;

                    if (nacimiento <= anio && fallecimiento > anio) {
                        System.out.printf("%d. %s%n", contador++, autor);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Año inválido.");
        }
    }

    private void listarLibrosPorIdioma() {
        List<Libro> libros = libroRepository.findAll();
        Set<String> idiomas = libros.stream()
                .map(Libro::getIdioma)
                .collect(Collectors.toSet());

        if (idiomas.isEmpty()) {
            System.out.println("❌ No hay libros registrados.");
            return;
        }

        System.out.println("===== IDIOMAS DISPONIBLES =====");
        int index = 1;
        List<String> listaIdiomas = new ArrayList<>(idiomas);
        for (String idioma : listaIdiomas) {
            System.out.println(index++ + " - " + idioma);
        }

        System.out.print("Seleccione el idioma → ");
        try {
            int opcion = Integer.parseInt(teclado.nextLine().trim());
            if (opcion < 1 || opcion > listaIdiomas.size()) {
                System.out.println("❌ Opción inválida.");
                return;
            }
            String idiomaSeleccionado = listaIdiomas.get(opcion - 1);
            System.out.println("===== LIBROS EN " + idiomaSeleccionado + " =====");
            int contador = 1;
            for (Libro libro : libros) {
                if (libro.getIdioma().equalsIgnoreCase(idiomaSeleccionado)) {
                    System.out.printf("%d. %s%n", contador++, libro);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Opción inválida.");
        }
    }
}
