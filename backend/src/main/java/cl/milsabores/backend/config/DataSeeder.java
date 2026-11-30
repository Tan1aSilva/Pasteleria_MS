package cl.milsabores.backend.config;

import cl.milsabores.backend.model.*;
import cl.milsabores.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;
    private final BoletaRepository boletaRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UsuarioRepository usuarioRepo,
            CategoriaRepository categoriaRepo,
            ProductoRepository productoRepo,
            BoletaRepository boletaRepo,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.categoriaRepo = categoriaRepo;
        this.productoRepo = productoRepo;
        this.boletaRepo = boletaRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsuarios();
        Map<String, Categoria> cats = seedCategorias();
        seedProductos(cats);
        seedBoletasDemo();
    }

    private void seedUsuarios() {
        createUserIfMissing("Admin Mil Sabores", "admin@milsabores.cl", "admin123",
                LocalDate.of(1990, 1, 1), "+56 9 1111 1111", "Av. Providencia 1234", "", "", Rol.ADMIN);

        createUserIfMissing("Vendedor Mil Sabores", "vendedor@milsabores.cl", "vendedor123",
                LocalDate.of(1995, 6, 15), "+56 9 2222 2222", "Sucursal Central", "", "", Rol.VENDEDOR);

        createUserIfMissing("Rosa Martinez", "rosa@gmail.com", "rosa123",
                LocalDate.of(1968, 8, 12), "+56 9 3333 3333", "Av. Irarrázaval 2500", "", "Manjar", Rol.CLIENTE);

        createUserIfMissing("Benjamin Escudero", "benjae7@duocuc.cl", "123456",
                LocalDate.of(2003, 5, 20), "+56 9 4444 4444", "Av. Vicuña Mackenna 4917", "FELICES50", "Chocolate", Rol.CLIENTE);
    }

    private void createUserIfMissing(String nombre, String email, String rawPass, LocalDate nacimiento,
                                     String telefono, String direccion, String codigo, String preferencia, Rol rol) {
        if (!usuarioRepo.existsByEmailIgnoreCase(email)) {
            Usuario u = new Usuario();
            u.setNombre(nombre);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode(rawPass));
            u.setFechaNacimiento(nacimiento);
            u.setTelefono(telefono);
            u.setDireccion(direccion);
            u.setCodigo(codigo);
            u.setPreferencia(preferencia);
            u.setRol(rol);
            usuarioRepo.save(u);
        }
    }

    private Map<String, Categoria> seedCategorias() {
        String[][] categorias = {
            {"Tortas Cuadradas", "Tortas artesanales de formato cuadrado"},
            {"Tortas Circulares", "Tortas clásicas de formato circular"},
            {"Postres Individuales", "Porciones individuales de repostería fina"},
            {"Productos Sin Azucar", "Alternativas endulzadas de forma natural"},
            {"Pasteleria Tradicional", "Recetas clásicas tradicionales"},
            {"Productos Sin Gluten", "Elaborados con harinas libres de gluten"},
            {"Productos Vegana", "100% libres de ingredientes de origen animal"},
            {"Tortas Especiales", "Diseños exclusivos para celebraciones"}
        };

        Map<String, Categoria> map = new HashMap<>();
        for (String[] c : categorias) {
            Categoria cat = categoriaRepo.findByNombreIgnoreCase(c[0])
                    .orElseGet(() -> categoriaRepo.save(new Categoria(c[0], c[1])));
            map.put(c[0], cat);
        }
        return map;
    }

    private void seedProductos(Map<String, Categoria> cats) {
        Object[][] productos = {
            {"TC001", "Tortas Cuadradas", "Torta Cuadrada de Chocolate", "Cuadrada", "Familiar", 45000, 15, "Torta cuadrada de chocolate.jpg",
             "Deliciosa torta de chocolate con capas de ganache y un toque de avellanas.",
             "Inspirada en los grandes banquetes europeos del siglo XIX. Nuestra pastelería adoptó la técnica del ganache de cacao para crear bizcochos de capas cuadradas."},
            {"TC002", "Tortas Cuadradas", "Torta Cuadrada de Frutas", "Cuadrada", "Mediano", 50000, 12, "Torta cuadrada de frutas.jpg",
             "Una mezcla de frutas frescas y crema chantilly sobre bizcocho de vainilla.",
             "Nacida de la celebración de las cosechas primaverales en el valle central de Chile, combinando frutas de estación con crema chantilly."},
            {"TT001", "Tortas Circulares", "Torta Circular de Vainilla", "Circular", "Familiar", 40000, 18, "Torta de vainilla.webp",
             "Bizcocho de vainilla clásico relleno con crema pastelera y glaseado dulce.",
             "La receta de bizcocho clásico de vainilla ha sido el pilar fundamental de nuestra pastelería desde su fundación hace 50 años."},
            {"TT002", "Tortas Circulares", "Torta Circular de Manjar", "Circular", "Mediano", 42000, 14, "Torta Circular de Manjar.webp",
             "Torta tradicional chilena con manjar y nueces, un deleite clásico.",
             "El manjar es un pilar de la identidad repostera chilena desde la época colonial. Rinde homenaje a las recetas de los antiguos conventos."},
            {"PI001", "Postres Individuales", "Mousse de Chocolate", "Circular", "Individual", 5000, 30, "Mausse de chocolate.jpg",
             "Postre individual cremoso y suave, hecho con chocolate de alta calidad.",
             "Derivado del clásico mousse francés del siglo XVIII, adaptado en porciones individuales para ofrecer una experiencia intensa de cacao."},
            {"PI002", "Postres Individuales", "Tiramisu Clasico", "Cuadrada", "Individual", 5500, 25, "Tiramisu clasico.jpg",
             "Un postre italiano individual con capas de café, mascarpone y cacao.",
             "Originario de la región del Véneto en Italia. Elaborado con café tostado local y queso mascarpone de textura artesanal."},
            {"PSA001", "Productos Sin Azucar", "Torta Sin Azucar de Naranja", "Circular", "Mediano", 48000, 10, "Torta de naranja sin azucar.webp",
             "Torta ligera y deliciosa, endulzada naturalmente.",
             "Desarrollada en colaboración con estudiantes de nutrición para rescatar los aceites esenciales cítricos sin azúcares refinados."},
            {"PSA002", "Productos Sin Azucar", "Cheesecake Sin Azucar", "Circular", "Familiar", 47000, 10, "Cheesecake Sin Azucar.jpg",
             "Suave y cremoso, este cheesecake es una opción perfecta sin culpa.",
             "Inspirado en las tartas de queso americanas pero reformulado con endulzantes naturales para disfrutar por igual."},
            {"PT001", "Pasteleria Tradicional", "Empanada de Manzana", "Circular", "Individual", 3000, 40, "Empanada de Manzana.jpg",
             "Pastelería tradicional rellena de manzanas especiadas.",
             "Representa la fusión entre empanadas tradicionales y los abundantes manzanos del sur de Chile, horneada con canela."},
            {"PT002", "Pasteleria Tradicional", "Tarta de Santiago", "Circular", "Familiar", 6000, 20, "Tarta de santiago.jpg",
             "Tradicional tarta española hecha con almendras, azúcar y huevos.",
             "Receta gallega con más de 500 años de historia. Destaca por su masa de almendras molidas y la silueta de la Cruz de Santiago."},
            {"PG001", "Productos Sin Gluten", "Brownie Sin Gluten", "Cuadrada", "Individual", 4000, 35, "Brawnie sin gluten.webp",
             "Rico y denso, este brownie es perfecto para quienes evitan el gluten.",
             "Evolución del brownie de Boston de 1893, adaptado mediante harinas alternas de frutos secos para mantener su interior húmedo."},
            {"PG002", "Productos Sin Gluten", "Pan Sin Gluten", "Cuadrada", "Mediano", 3500, 28, "Pan Sin Gluten.jpg",
             "Suave y esponjoso, ideal para acompañar cualquier comida.",
             "Receta artesanal desarrollada para ofrecer la corteza dorada y la miga esponjosa del pan tradicional sin trigo."},
            {"PV001", "Productos Vegana", "Torta Vegana de Chocolate", "Circular", "Familiar", 50000, 8, "tarta vegana de chocolate.jpg",
             "Torta de chocolate húmeda hecha sin productos de origen animal.",
             "Fórmula contemporánea que sustituye lácteos y huevos por aceites vegetales prensados en frío y manteca de cacao pura."},
            {"PV002", "Productos Vegana", "Galletas Veganas de Avena", "Circular", "Individual", 4500, 45, "Galletas veganas de avena.webp",
             "Crujientes y sabrosas galletas ideales para un snack saludable.",
             "Basadas en los snacks energéticos campestres, utilizando avena integral en hojuelas y miel de caña vegetal."},
            {"TE001", "Tortas Especiales", "Torta Especial de Cumpleanos", "Circular", "Familiar", 55000, 6, "Torta Especial de Cumpleanos.jpg",
             "Diseñada especialmente para celebraciones con decoraciones únicas.",
             "Un modelo festivo atemporal creado para conmemorar las reuniones familiares que han marcado medio siglo de historia."},
            {"TE002", "Tortas Especiales", "Torta Especial de Boda", "Circular", "Familiar", 60000, 5, "Torta Especial de Boda.webp",
             "Elegante y deliciosa, diseñada para ser el centro de atención.",
             "Inspirada en las construcciones con las que la pastelería participó en el Récord Guinness de la torta más grande de Chile en 1995."}
        };

        for (Object[] p : productos) {
            String codigo = (String) p[0];
            if (productoRepo.findByCodigoIgnoreCase(codigo).isEmpty()) {
                Producto prod = new Producto();
                prod.setCodigo(codigo);
                prod.setCategoria(cats.get((String) p[1]));
                prod.setNombre((String) p[2]);
                prod.setForma((String) p[3]);
                prod.setTamano((String) p[4]);
                prod.setPrecio((Integer) p[5]);
                prod.setStock((Integer) p[6]);
                prod.setImagen((String) p[7]);
                prod.setDescripcion((String) p[8]);
                prod.setHistoria((String) p[9]);
                productoRepo.save(prod);
            }
        }
    }

    private void seedBoletasDemo() {
        if (boletaRepo.count() > 0) return;

        Usuario rosa = usuarioRepo.findByEmailIgnoreCase("rosa@gmail.com").orElse(null);
        Producto tortaManjar = productoRepo.findByCodigoIgnoreCase("TT002").orElse(null);
        Producto mousse = productoRepo.findByCodigoIgnoreCase("PI001").orElse(null);

        if (rosa != null && tortaManjar != null && mousse != null) {
            Boleta b1 = new Boleta();
            b1.setCodigo("PED-1001");
            b1.setUsuario(rosa);
            b1.setClienteNombre(rosa.getNombre());
            b1.setDireccion("Av. Irarrázaval 2500");
            b1.setComuna("Ñuñoa");
            b1.setFecha(LocalDateTime.now().minusDays(1));
            b1.setFechaEntrega(LocalDate.now().plusDays(2));
            b1.setMetodoPago("webpay");
            b1.setEstado("Preparando");

            DetalleBoleta d1 = new DetalleBoleta();
            d1.setProducto(tortaManjar);
            d1.setCantidad(1);
            d1.setPrecioUnitario(tortaManjar.getPrecio());
            d1.setSubtotal(tortaManjar.getPrecio());
            d1.setMensaje("Feliz Aniversario");
            b1.addDetalle(d1);

            DetalleBoleta d2 = new DetalleBoleta();
            d2.setProducto(mousse);
            d2.setCantidad(2);
            d2.setPrecioUnitario(mousse.getPrecio());
            d2.setSubtotal(mousse.getPrecio() * 2);
            d2.setMensaje("");
            b1.addDetalle(d2);

            int subtotal = tortaManjar.getPrecio() + (mousse.getPrecio() * 2);
            int descuento = (int) Math.round(subtotal * 0.50); // Rosa >= 50 años
            b1.setSubtotal(subtotal);
            b1.setDescuento(descuento);
            b1.setTortaGratis(0);
            b1.setEnvio(3000);
            b1.setTotal(subtotal - descuento + 3000);

            boletaRepo.save(b1);
        }
    }
}
