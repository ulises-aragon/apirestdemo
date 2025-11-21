package edu.sv.ues.dam235.apirestdemo.implementations;

import edu.sv.ues.dam235.apirestdemo.dtos.CreateProductDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.ProductDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.ResponseDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.UpdateProductDTO;
import edu.sv.ues.dam235.apirestdemo.entities.Product;
import edu.sv.ues.dam235.apirestdemo.exceptions.ResourceNotFound;
import edu.sv.ues.dam235.apirestdemo.repositories.ProductRepository;
import edu.sv.ues.dam235.apirestdemo.services.ProductServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ProductsImpl implements ProductServices {
    private final ProductRepository productRepository;
    
    private ProductsImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    @Override
    public Page<ProductDTO> getProducts(Pageable pageable, String search) {
        Page<Product> page;
        if (search == null || search.trim().isEmpty()) {
            page = productRepository.findAll(pageable);
        } else {
            page = productRepository.findByNameContainingIgnoreCase(search, pageable);
        }

        return page.map(p -> new ProductDTO(p.getCode(), p.getName(), p.isStatus()));
    }

    @Override
    public ResponseDTO createProduct(CreateProductDTO createProductDTO) {
        try {
            if (createProductDTO.getName() == null || createProductDTO.getName().trim().isEmpty()) {
                return new ResponseDTO(false, "El nombre del producto es requerido");
            }

            if (createProductDTO.getName().length() < 3) {
                return new ResponseDTO(false, "El nombre del producto debe tener mínimo 3 caracteres");
            }

            if (createProductDTO.getName().length() > 255) {
                return new ResponseDTO(false, "El nombre del producto no puede exceder 255 caracteres");
            }

            Product newProduct = new Product();
            newProduct.setName(createProductDTO.getName());
            newProduct.setStatus(true);

            Product savedProduct = this.productRepository.save(newProduct);

            ProductDTO productDTO = new ProductDTO(
                    savedProduct.getCode(),
                    savedProduct.getName(),
                    savedProduct.isStatus()
            );

            ResponseDTO response = new ResponseDTO(true, "Producto creado exitosamente");
            response.setData(productDTO);

            log.info("Producto creado exitosamente. ID: {}, Nombre: {}", 
                    savedProduct.getCode(), savedProduct.getName());

            return response;

        } catch (Exception e) {
            log.error("Error al crear producto: {}", e);
            return new ResponseDTO(false, "Error al crear el producto: " + e.getMessage());
        }
    }

    @Override
    public ResponseDTO updateProduct(Integer code, UpdateProductDTO updateProductDTO) throws ResourceNotFound {
        try {
            Optional<Product> optionalProduct = this.productRepository.findById(code);
            if (optionalProduct.isEmpty()) {
                throw new ResourceNotFound("Producto con código " + code + " no encontrado");
            }

            Product product = optionalProduct.get();
            boolean changed = false;

            if (updateProductDTO.getName() != null) {
                String name = updateProductDTO.getName();
                if (name.isEmpty()) {
                    return new ResponseDTO(false, "El nombre no puede estar vacío");
                }
                if (name.length() < 3) {
                    return new ResponseDTO(false, "El nombre debe tener mínimo 3 caracteres");
                }
                if (name.length() > 255) {
                    return new ResponseDTO(false, "El nombre no puede exceder 255 caracteres");
                }
                product.setName(name);
                changed = true;
            }

            if (!changed) {
                return new ResponseDTO(false, "No se proveyeron cambios para aplicar");
            }

            Product saved = this.productRepository.save(product);

            ProductDTO productDTO = new ProductDTO(
                    saved.getCode(),
                    saved.getName(),
                    saved.isStatus()
            );

            ResponseDTO response = new ResponseDTO(true, "Producto actualizado correctamente");
            response.setData(productDTO);

            log.info("Producto actualizado. ID: {}, Nombre: {}", saved.getCode(), saved.getName());

            return response;
        } catch (ResourceNotFound e) {
            throw e;
        } catch (Exception e) {
            log.error("Error actualizando producto {}: {}", code, e.getMessage(), e);
            return new ResponseDTO(false, "Error al actualizar el producto: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteProduct(Integer code) throws ResourceNotFound {
        Optional<Product> optionalProduct = this.productRepository.findById(code);
        if (optionalProduct.isEmpty()) {
            throw new ResourceNotFound("Producto con código " + code + " no encontrado");
        }
        try {
            this.productRepository.delete(optionalProduct.get());
            log.info("Producto eliminado. ID: {}", code);
            return true;
        } catch (Exception e) {
            log.error("Error eliminando producto {}: {}", code, e.getMessage(), e);
            return false;
        }
    }
}
