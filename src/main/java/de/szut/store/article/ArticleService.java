package de.szut.store.article;

import de.szut.store.Exchangerateservice.ExchangerateService;
import de.szut.store.exceptionhandling.ResourceNotFoundException;
import de.szut.store.mapping.MappingService;
import de.szut.store.supplier.SupplierEntity;
import de.szut.store.supplier.SupplierService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService {
    private final ArticleRepository repository;
    private final SupplierService supplierService;
    private final MappingService mappingService;
    private final ExchangerateService exchangerateService;

    public ArticleService(ArticleRepository repository, SupplierService supplierService, MappingService mappingService, ExchangerateService exchangerateService) {
        this.repository = repository;
        this.supplierService = supplierService;
        this.mappingService = mappingService;
        this.exchangerateService = exchangerateService;
    }

    public List<ArticleEntity> readAll(){
        return this.repository.findAll();
    }

    public GetArticleDto getArticle(long id, String currencyCode){
        ArticleEntity article = this.repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found on : "+ id));
        GetArticleDto dto = this.mappingService.mapArticleToGetArticleDto(article, currencyCode);
        if(!currencyCode.equals("EUR")){
            double convertedPrice = this.exchangerateService.convert("EUR", currencyCode, article.getPrice());
            dto.setPrice(convertedPrice);
        }
        return dto;
    }

    public ArticleEntity readByDesignation(String designation){
        ArticleEntity article = this.repository.findByDesignation(designation);
        if(article == null){
            new ResourceNotFoundException("Article not found on : "+ designation);
        }
        return article;
    }

    public ArticleEntity createBySupplierId(long supplierId, ArticleEntity article) {
        SupplierEntity supplier = this.supplierService.readById(supplierId);
        article.setSupplier(supplier);
        supplier.addArticle(article);
        return this.repository.save(article);
    }
}
