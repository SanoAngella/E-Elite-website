package com.elitemedical.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Applies a dark theme to the Swagger UI page (/swagger-ui.html).
 *
 * springdoc has no config property for custom CSS, but it does look for a
 * bean of this type before creating its own default one (its bean method
 * is @ConditionalOnMissingBean(SwaggerIndexTransformer.class)) - so simply
 * registering this bean is enough to take over. It lets every resource
 * through unchanged except swagger-ui's main stylesheet, onto which it
 * appends dark-theme overrides; later rules in the same file win over the
 * earlier ones for the same selector, so this doesn't need to touch or
 * replace anything Swagger UI itself ships.
 */
@Component
public class SwaggerDarkThemeTransformer implements SwaggerIndexTransformer {

    private static final String DARK_THEME_CSS = """

            /* ---- Elite Medical dark theme (appended by SwaggerDarkThemeTransformer) ---- */
            body { background: #1a1d23; }
            .swagger-ui .topbar { background-color: #111318; border-bottom: 1px solid #2a2e37; }
            .swagger-ui .info .title,
            .swagger-ui .info a,
            .swagger-ui .info p,
            .swagger-ui .info li,
            .swagger-ui .info table,
            .swagger-ui .opblock-tag,
            .swagger-ui .opblock-tag small,
            .swagger-ui .opblock .opblock-summary-operation-id,
            .swagger-ui .opblock .opblock-summary-path,
            .swagger-ui .opblock .opblock-summary-path__deprecated,
            .swagger-ui .opblock .opblock-summary-description,
            .swagger-ui .opblock-description-wrapper,
            .swagger-ui .opblock-description-wrapper p,
            .swagger-ui .responses-inner h4,
            .swagger-ui .responses-inner h5,
            .swagger-ui .response-col_status,
            .swagger-ui .response-col_links,
            .swagger-ui table thead tr td,
            .swagger-ui table thead tr th,
            .swagger-ui .parameter__name,
            .swagger-ui .parameter__type,
            .swagger-ui .parameter__in,
            .swagger-ui .prop-format,
            .swagger-ui .model-title,
            .swagger-ui .model,
            .swagger-ui section.models h4,
            .swagger-ui section.models.is-open h4,
            .swagger-ui .dialog-ux .modal-ux-header h3,
            .swagger-ui label,
            .swagger-ui .tab li,
            .swagger-ui .opblock .opblock-section-header h4 {
              color: #d7dae0 !important;
            }
            .swagger-ui .scheme-container { background: #1a1d23; box-shadow: none; border-bottom: 1px solid #2a2e37; }
            .swagger-ui .opblock { background: #20242c; border-color: #2a2e37; }
            .swagger-ui .opblock .opblock-section-header { background: #20242c; }
            .swagger-ui .opblock.opblock-get { background: rgba(97,175,254,.1); border-color: #61affe; }
            .swagger-ui .opblock.opblock-post { background: rgba(73,204,144,.1); border-color: #49cc90; }
            .swagger-ui .opblock.opblock-delete { background: rgba(249,62,62,.1); border-color: #f93e3e; }
            .swagger-ui .opblock.opblock-put { background: rgba(252,161,48,.1); border-color: #fca130; }
            .swagger-ui .opblock-body pre.microlight,
            .swagger-ui .highlight-code { background: #14161b !important; }
            .swagger-ui section.models { background: #20242c; border-color: #2a2e37; }
            .swagger-ui section.models .model-container { background: #262b34; }
            .swagger-ui input[type=text],
            .swagger-ui input[type=password],
            .swagger-ui input[type=search],
            .swagger-ui input[type=email],
            .swagger-ui textarea {
              background: #14161b; color: #d7dae0; border-color: #3a3f4b;
            }
            .swagger-ui table thead tr th,
            .swagger-ui table tbody tr td { border-color: #2a2e37 !important; }
            """;

    @Override
    public Resource transform(HttpServletRequest request, Resource resource, ResourceTransformerChain transformerChain)
            throws IOException {
        Resource transformed = transformerChain.transform(request, resource);

        String filename = transformed.getFilename();
        if (filename == null || !filename.endsWith("swagger-ui.css")) {
            return transformed;
        }

        String original = new String(transformed.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        byte[] withDarkTheme = (original + DARK_THEME_CSS).getBytes(StandardCharsets.UTF_8);
        return new TransformedResource(transformed, withDarkTheme);
    }
}
