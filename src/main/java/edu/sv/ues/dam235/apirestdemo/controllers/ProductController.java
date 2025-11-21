package edu.sv.ues.dam235.apirestdemo.controllers;

import edu.sv.ues.dam235.apirestdemo.dtos.CreateProductDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.ProductDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.ResponseDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.UpdateProductDTO;
import edu.sv.ues.dam235.apirestdemo.exceptions.ResourceNotFound;
import edu.sv.ues.dam235.apirestdemo.services.ProductServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/products")
public class ProductController {
    final private ProductServices productServices;
    
    private ProductController(ProductServices productServices) {
        this.productServices = productServices;
    }
    
    @GetMapping
    public ResponseEntity<Page<ProductDTO>> getProducts(@RequestParam(value="search", required=false) String search, Pageable pageable) {
        try {
            Page<ProductDTO> page = productServices.getProducts(pageable, search);
            if (page.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(page);
        } catch (Exception e) {
            log.error("Error en getProducts: {}", e.getMessage(), e);
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping
    public ResponseEntity<ResponseDTO> createProduct(@RequestBody CreateProductDTO createProductDTO) {
        try {
            System.out.println("Producto DTO enviado: " + createProductDTO.toString());
            ResponseDTO response = productServices.createProduct(createProductDTO);

            if (response.isSuccess()) {
                return ResponseEntity.status(201).body(response);
            } else {
                return ResponseEntity.status(400).body(response);
            }
        } catch (Exception e) {
            log.error("Error en creación de producto: {}", e);
            return ResponseEntity.status(500).body(
                new ResponseDTO(false, "Error al crear el producto: " + e.getMessage())
            );
        }
    }

    @PutMapping("/{code}")
    public ResponseEntity<ResponseDTO> updateProduct(@PathVariable Integer code, @Validated @RequestBody UpdateProductDTO updateProductDTO) {
        try {
            System.out.println("Actualizacion de producto DTO enviado: " + updateProductDTO.toString());
            ResponseDTO response = productServices.updateProduct(code, updateProductDTO);

            if (response.isSuccess()) {
                return ResponseEntity.status(201).body(response);
            } else {
                return ResponseEntity.status(400).body(response);
            }
        } catch (ResourceNotFound e) {
            return ResponseEntity.status(404).body(new ResponseDTO(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Error actualizando producto {}: {}", code, e.getMessage(), e);
            return ResponseEntity.status(500).body(new ResponseDTO(false, "Error al actualizar el producto"));
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<ResponseDTO> deleteProduct(@PathVariable Integer code) {
        try {
            boolean deleted = productServices.deleteProduct(code);
            if (deleted) {
                return ResponseEntity.ok(new ResponseDTO(true, "Producto eliminado correctamente"));
            } else {
                return ResponseEntity.status(404).body(new ResponseDTO(false, "Producto no encontrado"));
            }
        } catch (ResourceNotFound e) {
            return ResponseEntity.status(404).body(new ResponseDTO(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Error eliminando producto {}: {}", code, e.getMessage(), e);
            return ResponseEntity.status(500).body(new ResponseDTO(false, "Error al eliminar el producto"));
        }
    }
}
