package ferreteria_backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ferreteria_backend.model.Categoria;
import ferreteria_backend.repository.CategoriaRepository;

@Configuration
public class DatosInicialesTienda {

  @Bean
  CommandLineRunner cargarCatalogoInicial(CategoriaRepository catRepo) {
    return args -> {
      if (catRepo.count() == 0) {
        Categoria electricas = new Categoria();
        electricas.setNombre("Herramientas Eléctricas");
        electricas.setDescripcion("Taladros, sierras y esmeriles");
        catRepo.save(electricas);

        Categoria manuales = new Categoria();
        manuales.setNombre("Herramientas Manuales");
        manuales.setDescripcion("Martillos, destornilladores y llaves");
        catRepo.save(manuales);

      }
    };
  }
}