package edu.sv.ues.dam235.apirestdemo.services;

import edu.sv.ues.dam235.apirestdemo.dtos.CreateProductDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.ProductDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.ResponseDTO;
import edu.sv.ues.dam235.apirestdemo.dtos.UpdateProductDTO;
import edu.sv.ues.dam235.apirestdemo.exceptions.ResourceNotFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductServices {
    public Page<ProductDTO> getProducts(Pageable pageable, String search);
    public ResponseDTO createProduct(CreateProductDTO createProductDTO);
    public ResponseDTO updateProduct(Integer code, UpdateProductDTO updateProductDTO) throws ResourceNotFound;
    public boolean deleteProduct(Integer code) throws ResourceNotFound;
}