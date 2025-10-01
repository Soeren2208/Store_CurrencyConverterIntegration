package de.szut.store.article;

import de.szut.store.Exchangerateservice.ExchangerateService;
import de.szut.store.mapping.MappingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedList;
import java.util.List;

@RestController
@RequestMapping("/store/article")
public class ArticleController {
    private final ArticleService service;
    private final MappingService mappingService;
    private final ExchangerateService exchangerateService;

    public ArticleController(ArticleService service, MappingService mappingService, ExchangerateService exchangerateService) {
        this.service = service;
        this.mappingService = mappingService;
        this.exchangerateService = exchangerateService;
    }

    @GetMapping()
    public ResponseEntity<List<GetArticleDto>> getAllArticles(){
        List<ArticleEntity> articles = this.service.readAll();
        List<GetArticleDto> list = new LinkedList<>();
        for (ArticleEntity article: articles) {
            list.add(this.mappingService.mapArticleToGetArticleDto(article, "EUR"));
        }
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetArticleDto> getArticleById(@RequestParam(name = "currencyCode", defaultValue = "EUR") String currencyCode, @PathVariable Long id) {
        ArticleEntity article = this.service.readById(id);
        GetArticleDto dto = this.mappingService.mapArticleToGetArticleDto(article, currencyCode);
        if(!currencyCode.equals("EUR")){
            double actualPrice = this.exchangerateService.convert("EUR", currencyCode, article.getPrice());
            dto.setPrice(actualPrice);
        }
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @PostMapping("/{supplierId}")
    public ResponseEntity<GetArticleDto> createArticle(@PathVariable Long supplierId, @Valid @RequestBody final AddArticleDto dto){
        ArticleEntity article= this.mappingService.mapAddArticleDtoToArticle(dto);
        article = this.service.createBySupplierId(supplierId, article);
        GetArticleDto request = this.mappingService.mapArticleToGetArticleDto(article, "EUR");
        return new ResponseEntity<>(request, HttpStatus.CREATED);
    }
}