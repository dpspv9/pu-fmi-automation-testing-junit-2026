package pu.fmi.modelrent.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.AiModel;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;
import pu.fmi.modelrent.service.PriceCalculator;

/** Каталогът с модели и ценовият калкулатор през HTTP. */
@RestController
@RequestMapping("/api/models")
@Tag(name = "Модели", description = "Каталогът и ценовият калкулатор")
public class ModelController {

  private final ModelRepository modelRepository;
  private final PriceCalculator priceCalculator;

  public ModelController(ModelRepository modelRepository, PriceCalculator priceCalculator) {
    this.modelRepository = modelRepository;
    this.priceCalculator = priceCalculator;
  }

  @GetMapping
  @Operation(summary = "Всички копия на модели в каталога")
  public List<AiModel> findAll() {
    return modelRepository.findAll();
  }

  @GetMapping("/{name}")
  @Operation(summary = "Едно копие на модел по име")
  public AiModel findByName(@PathVariable String name) {
    AiModel model = modelRepository.findByName(name);
    if (model == null) {
      throw new ModelRentException("Model not found");
    }
    return model;
  }

  @GetMapping("/{name}/price")
  @Operation(summary = "Колко би струвала задача с толкова токени за тази роля")
  public BigDecimal price(@PathVariable String name, @RequestParam long tokens,
      @RequestParam Role role) {
    AiModel model = modelRepository.findByName(name);
    if (model == null) {
      throw new ModelRentException("Model not found");
    }
    return priceCalculator.calculate(model, tokens, role);
  }
}
