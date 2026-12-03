
package configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

import java.math.BigDecimal;
import java.util.List;

public class OpenApiConfiguration {

    public static OpenAPI create() {

        return new OpenAPI()
                .openapi("3.0.3")
                .info(new Info()
                        .title("Spruce Doctor API")
                        .description("""
                                REST API для анализа состояния еловых лесов
                                с использованием спектральных индексов
                                спутниковых снимков.
                                """)
                        .version("1.0.0"))
                .paths(createPaths())
                .components(createComponents());
    }

    private static Paths createPaths() {

        Paths paths = new Paths();

        // POST и GET /api/analysis
        paths.addPathItem("/api/analysis",
                new PathItem()
                        .post(new Operation()
                                .operationId("createAnalysis")
                                .tags(List.of("Analysis"))
                                .summary("Создать анализ")
                                .description("""
                                Создаёт задачу анализа выбранного
                                лесного участка и ставит её в очередь.
                                """)
                                .requestBody(new RequestBody()
                                        .required(true)
                                        .content(jsonContent(
                                                schemaRef("CreateAnalysisRequest")
                                        )))
                                .responses(new ApiResponses()
                                        .addApiResponse("202",
                                                jsonResponse(
                                                        "Анализ поставлен в очередь",
                                                        schemaRef("CreateAnalysisResponse")
                                                ))
                                        .addApiResponse("400",
                                                errorResponse("Некорректные данные запроса"))
                                        .addApiResponse("415",
                                                errorResponse("Ожидается application/json"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
                        .get(new Operation()
                                .operationId("getAnalyses")
                                .tags(List.of("Analysis"))
                                .summary("Получить список анализов")
                                .description("""
                                Возвращает список анализов
                                с поддержкой пагинации.
                                """)
                                .addParametersItem(queryParameter(
                                        "page",
                                        "Номер страницы",
                                        "1"
                                ))
                                .addParametersItem(queryParameter(
                                        "pageSize",
                                        "Количество элементов на странице (от 1 до 100)",
                                        "10"
                                ))
                                .responses(new ApiResponses()
                                        .addApiResponse("200",
                                                jsonResponse(
                                                        "Список анализов",
                                                        schemaRef("AnalysisPage")
                                                ))
                                        .addApiResponse("400",
                                                errorResponse("Некорректные параметры пагинации"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
        );

        // GET /api/analysis/{id}
        paths.addPathItem("/api/analysis/{id}",
                new PathItem()
                        .get(new Operation()
                                .operationId("getAnalysis")
                                .tags(List.of("Analysis"))
                                .summary("Получить информацию об анализе")
                                .addParametersItem(idParameter())
                                .responses(new ApiResponses()
                                        .addApiResponse("200",
                                                jsonResponse(
                                                        "Информация об анализе",
                                                        schemaRef("AnalysisTask")
                                                ))
                                        .addApiResponse("400",
                                                errorResponse("Некорректный UUID"))
                                        .addApiResponse("404",
                                                errorResponse("Анализ не найден"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
        );

        // DELETE /api/analysis/{id}
        paths.addPathItem("/api/analysis/{id}",
                new PathItem()
                        .delete(new Operation()
                                .operationId("deleteAnalysis")
                                .tags(List.of("Analysis"))
                                .summary("Удалить анализ")
                                .description("""
                                        Удаляет задачу анализа и связанные
                                        с ней результаты.
                                        Анализ нельзя удалить во время обработки.
                                        """)
                                .addParametersItem(idParameter())
                                .responses(new ApiResponses()
                                        .addApiResponse("204",
                                                new ApiResponse()
                                                        .description("Анализ успешно удалён"))
                                        .addApiResponse("400",
                                                errorResponse("Некорректный UUID"))
                                        .addApiResponse("404",
                                                errorResponse("Анализ не найден"))
                                        .addApiResponse("409",
                                                errorResponse("Анализ ещё обрабатывается"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
        );

        // GET /api/analysis/{id}/results
        paths.addPathItem("/api/analysis/{id}/results",
                new PathItem()
                        .get(new Operation()
                                .operationId("getAnalysisResults")
                                .tags(List.of("Results"))
                                .summary("Получить список результатов анализа")
                                .addParametersItem(idParameter())
                                .responses(new ApiResponses()
                                        .addApiResponse("200",
                                                jsonResponse(
                                                        "Список результатов",
                                                        arraySchemaRef("AnalysisResult")
                                                ))
                                        .addApiResponse("400",
                                                errorResponse("Некорректный UUID"))
                                        .addApiResponse("404",
                                                errorResponse("Анализ не найден"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
        );

        // GET /api/analysis/{id}/results/{index}
        paths.addPathItem("/api/analysis/{id}/results/{index}",
                new PathItem()
                        .get(new Operation()
                                .operationId("getAnalysisResult")
                                .tags(List.of("Results"))
                                .summary("Скачать результат анализа")
                                .description("""
                                        Возвращает GeoTIFF-файл выбранного
                                        спектрального индекса.
                                        """)
                                .addParametersItem(idParameter())
                                .addParametersItem(new Parameter()
                                        .name("index")
                                        .in("path")
                                        .required(true)
                                        .description("Название спектрального индекса")
                                        .schema(new StringSchema()
                                                ._enum(List.of(
                                                        "NDVI",
                                                        "NDMI",
                                                        "PRI",
                                                        "CIrededge"
                                                ))))
                                .responses(new ApiResponses()
                                        .addApiResponse("200",
                                                new ApiResponse()
                                                        .description("GeoTIFF-файл")
                                                        .content(new Content()
                                                                .addMediaType(
                                                                        "image/tiff",
                                                                        new MediaType()
                                                                                .schema(new Schema<>()
                                                                                        .type("string")
                                                                                        .format("binary"))
                                                                )))
                                        .addApiResponse("400",
                                                errorResponse("Некорректный UUID или индекс"))
                                        .addApiResponse("404",
                                                errorResponse("Результат не найден"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
        );

        // GET /api/analysis/{id}/results/archive
        paths.addPathItem("/api/analysis/{id}/results/archive",
                new PathItem()
                        .get(new Operation()
                                .operationId("getResultsArchive")
                                .tags(List.of("Results"))
                                .summary("Скачать архив результатов")
                                .description("""
                                        Возвращает ZIP-архив с результатами
                                        анализа. Доступен после завершения анализа.
                                        """)
                                .addParametersItem(idParameter())
                                .responses(new ApiResponses()
                                        .addApiResponse("200",
                                                new ApiResponse()
                                                        .description("ZIP-архив результатов")
                                                        .content(new Content()
                                                                .addMediaType(
                                                                        "application/zip",
                                                                        new MediaType()
                                                                                .schema(new Schema<>()
                                                                                        .type("string")
                                                                                        .format("binary"))
                                                                )))
                                        .addApiResponse("400",
                                                errorResponse("Некорректный UUID"))
                                        .addApiResponse("404",
                                                errorResponse("Анализ или результаты не найдены"))
                                        .addApiResponse("409",
                                                errorResponse("Анализ ещё не завершён"))
                                        .addApiResponse("500",
                                                errorResponse("Внутренняя ошибка сервера"))
                                )
                        )
        );

        return paths;
    }

    private static Components createComponents() {

        Components components = new Components();

        ObjectSchema errorSchema = new ObjectSchema();
        errorSchema.addProperties("error",
                        new StringSchema()
                                .description("Код ошибки"));
        errorSchema.addProperties("message",
                        new StringSchema()
                                .description("Описание ошибки"));

        components.addSchemas("ErrorResponse", errorSchema);

        ObjectSchema geoJsonSchema = new ObjectSchema();

        geoJsonSchema.addProperties("type",
                new StringSchema()
                        .description("Тип GeoJSON-объекта")
                        .example("Feature")
                        ._enum(List.of("Feature")));

        ObjectSchema propertiesSchema = new ObjectSchema();
        propertiesSchema.description(
                "Дополнительные свойства географического объекта"
        );

        geoJsonSchema.addProperties("properties", propertiesSchema);

        ObjectSchema geometrySchema = new ObjectSchema();

        geometrySchema.addProperties("type",
                new StringSchema()
                        .description("Тип геометрии")
                        .example("Polygon")
                        ._enum(List.of("Polygon")));

        ArraySchema coordinateSchema = new ArraySchema();
        coordinateSchema.description(
                "Координата в формате [долгота, широта]"
        );
        coordinateSchema.items(
                new NumberSchema()
                        .format("double")
                        .description("Долгота или широта")
        );
        coordinateSchema.setMinItems(2);
        coordinateSchema.setMaxItems(2);

        ArraySchema linearRingSchema = new ArraySchema();
        linearRingSchema.description(
                "Замкнутый контур полигона. " +
                        "Первая и последняя координаты должны совпадать"
        );
        linearRingSchema.items(coordinateSchema);
        linearRingSchema.setMinItems(4);

        ArraySchema polygonCoordinatesSchema = new ArraySchema();
        polygonCoordinatesSchema.description(
                "Массив контуров полигона. " +
                        "Первый контур является внешней границей, " +
                        "остальные при наличии обозначают отверстия"
        );
        polygonCoordinatesSchema.items(linearRingSchema);

        geometrySchema.addProperties(
                "coordinates",
                polygonCoordinatesSchema
        );

        geoJsonSchema.addProperties("geometry", geometrySchema);

        geoJsonSchema.addRequiredItem("type");
        geoJsonSchema.addRequiredItem("properties");
        geoJsonSchema.addRequiredItem("geometry");

        geometrySchema.addRequiredItem("type");
        geometrySchema.addRequiredItem("coordinates");

        ObjectSchema createRequest = new ObjectSchema();

        String geoJsonExample = """
        {
          "type": "Feature",
          "properties": {},
          "geometry": {
            "type": "Polygon",
            "coordinates": [
              [
                [27.0, 53.7],
                [27.6, 53.7],
                [27.6, 54.1],
                [27.0, 54.1],
                [27.0, 53.7]
              ]
            ]
          }
        }
        """.trim();

        createRequest.addProperties("geoJson",
                new StringSchema()
                        .description(
                                "GeoJSON выбранного лесного участка " +
                                        "в виде JSON-строки. Ожидается Feature " +
                                        "с геометрией Polygon."
                        )
                        .example(geoJsonExample));

        createRequest.addProperties("dateStart",
                new StringSchema()
                        .format("date")
                        .description("Начальная дата анализа")
                        .example("2025-05-01"));

        createRequest.addProperties("dateEnd",
                new StringSchema()
                        .format("date")
                        .description("Конечная дата анализа")
                        .example("2025-09-30"));

        createRequest.addProperties("cloudMax",
                new NumberSchema()
                        .format("double")
                        .description("Максимально допустимая облачность в процентах")
                        .minimum(BigDecimal.valueOf(0))
                        .maximum(BigDecimal.valueOf(100))
                        .example(20.0));

        createRequest.addRequiredItem("geoJson");
        createRequest.addRequiredItem("dateStart");
        createRequest.addRequiredItem("dateEnd");
        createRequest.addRequiredItem("cloudMax");

        components.addSchemas("CreateAnalysisRequest", createRequest);

        ObjectSchema createResponse = new ObjectSchema();
        createResponse.addProperties("id",
                        new StringSchema()
                                .format("uuid")
                                .description("Идентификатор задачи"));
        createResponse.addProperties("status",
                        new StringSchema()
                                .description("Начальный статус задачи")
                                .example("PENDING"));

        components.addSchemas("CreateAnalysisResponse", createResponse);

        ObjectSchema taskSchema = new ObjectSchema();
        taskSchema.addProperties("id",
                        new StringSchema().format("uuid"));
        taskSchema.addProperties("status",
                        new StringSchema()
                                .description("Статус обработки анализа")
                                ._enum(List.of(
                                        "PENDING",
                                        "PROCESSING",
                                        "COMPLETED",
                                        "FAILED"
                                )));
        taskSchema.addProperties("dateStart",
                        new StringSchema().format("date"));
        taskSchema.addProperties("dateEnd",
                        new StringSchema().format("date"));
        taskSchema.addProperties("cloudMax",
                        new Schema<Double>().type("number").format("double"));
        taskSchema.addProperties("errorMessage",
                        new StringSchema()
                                .description("Описание ошибки, если анализ завершился неудачно")
                                .nullable(true));
        taskSchema.addProperties("createdAt",
                        new StringSchema().format("date-time"));
        taskSchema.addProperties("updatedAt",
                        new StringSchema().format("date-time"));

        components.addSchemas("AnalysisTask", taskSchema);

        ObjectSchema pageSchema = new ObjectSchema();
        pageSchema.addProperties("items",
                        arraySchemaRef("AnalysisTask"));
        pageSchema.addProperties("page",
                        new Schema<Integer>().type("integer").format("int32"));
        pageSchema.addProperties("pageSize",
                        new Schema<Integer>().type("integer").format("int32"));
        pageSchema.addProperties("totalItems",
                        new Schema<Long>().type("integer").format("int64"));
        pageSchema.addProperties("totalPages",
                        new Schema<Long>().type("integer").format("int64"));

        components.addSchemas("AnalysisPage", pageSchema);

        ObjectSchema resultSchema = new ObjectSchema();
        resultSchema.addProperties("id",
                        new Schema<Long>().type("integer").format("int64"));
        resultSchema.addProperties("indexName",
                        new StringSchema()
                                ._enum(List.of(
                                        "NDVI",
                                        "NDMI",
                                        "PRI",
                                        "CIrededge"
                                )));
        resultSchema.addProperties("fileName",
                        new StringSchema());
        resultSchema.addProperties("createdAt",
                        new StringSchema().format("date-time"));

        components.addSchemas("AnalysisResult", resultSchema);

        return components;
    }

    private static Parameter idParameter() {

        return new Parameter()
                .name("id")
                .in("path")
                .required(true)
                .description("UUID задачи анализа")
                .schema(new StringSchema().format("uuid"));
    }

    private static Parameter queryParameter(
            String name,
            String description,
            String defaultValue
    ) {

        Schema<?> schema = new Schema<>()
                .type("integer")
                ._default(Integer.parseInt(defaultValue));

        return new Parameter()
                .name(name)
                .in("query")
                .description(description)
                .required(false)
                .schema(schema);
    }

    private static Schema<?> schemaRef(String name) {

        return new Schema<>()
                .$ref("#/components/schemas/" + name);
    }

    private static Schema<?> arraySchemaRef(String name) {

        return new Schema<>()
                .type("array")
                .items(schemaRef(name));
    }

    private static Content jsonContent(Schema<?> schema) {

        return new Content()
                .addMediaType(
                        "application/json",
                        new MediaType().schema(schema)
                );
    }

    private static ApiResponse jsonResponse(
            String description,
            Schema<?> schema
    ) {

        return new ApiResponse()
                .description(description)
                .content(jsonContent(schema));
    }

    private static ApiResponse errorResponse(String description) {

        return jsonResponse(
                description,
                schemaRef("ErrorResponse")
        );
    }
}
