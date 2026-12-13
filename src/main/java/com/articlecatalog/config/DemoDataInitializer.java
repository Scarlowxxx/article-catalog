package com.articlecatalog.config;

import com.articlecatalog.model.Article;
import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.service.FileStorageService;
import com.articlecatalog.service.PdfTextExtractorService;
import com.articlecatalog.util.FileUtil;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Демонстрационные данные для первого запуска (app.demo.enabled=true).
 * Текст PDF латиницей: стандартные шрифты PDF не поддерживают кириллицу без встраивания.
 */
@Component
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String DEMO_PASSWORD = "demo12345";

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final PdfTextExtractorService pdfTextExtractorService;

    public DemoDataInitializer(UserRepository userRepository,
                               ArticleRepository articleRepository,
                               PasswordEncoder passwordEncoder,
                               FileStorageService fileStorageService,
                               PdfTextExtractorService pdfTextExtractorService) {
        this.userRepository = userRepository;
        this.articleRepository = articleRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
        this.pdfTextExtractorService = pdfTextExtractorService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (articleRepository.count() > 0) {
            log.info("Демо-данные пропущены: каталог уже содержит статьи");
            return;
        }

        User ivanov = ensureUser("ivanov");
        User petrov = ensureUser("petrov");

        create(ivanov, "Методы поиска текстовой информации", "Иванов И.И., Петров П.П.", 2024,
                "search, web, index",
                "Text Information Retrieval Methods",
                """
                This paper reviews classical and modern text information retrieval methods.
                We compare inverted index construction, vector space models and neural ranking.
                Special attention is paid to bibliographic search in scientific article catalogs.
                """);

        create(petrov, "Анализ данных в информационных системах", "Петров П.П.", 2023,
                "data, ml, analytics",
                "Data Analysis in Information Systems",
                """
                The study covers machine learning pipelines applied to enterprise analytics.
                Topics include feature engineering, model validation and data quality control.
                """);

        create(ivanov, "Индексирование больших текстовых корпусов", "Иванов И.И., Сидоров С.С.", 2025,
                "index, corpus, search",
                "Indexing Large Text Corpora",
                """
                We evaluate distributed indexing strategies for large text corpora.
                Benchmarks cover throughput, index size and query latency for full text search.
                """);

        Article restricted = create(petrov, "Закрытые методы оценки качества поиска", "Петров П.П.", 2022,
                "evaluation, private",
                "Restricted Search Quality Evaluation",
                """
                Internal report on search quality evaluation metrics.
                Access is restricted and granted to selected colleagues only.
                """);
        restricted.setPublic(false);
        restricted.shareWith(ivanov);
        articleRepository.save(restricted);

        log.info("Демо-данные созданы: пользователи ivanov/petrov (пароль {}), 4 статьи", DEMO_PASSWORD);
    }

    private User ensureUser(String login) {
        return userRepository.findByLogin(login)
                .orElseGet(() -> userRepository.save(
                        User.create(login, passwordEncoder.encode(DEMO_PASSWORD), Role.USER)));
    }

    private Article create(User owner, String title, String authors, int year, String keywords,
                           String pdfTitle, String pdfBody) {
        byte[] content = buildPdf(pdfTitle, pdfBody);
        String storedName = fileStorageService.storeBytes(content);

        Article article = Article.create(owner, title, authors, year, keywords,
                FileUtil.originalName(pdfTitle.replace(' ', '_') + ".pdf"),
                storedName, content.length);
        article.setContentText(pdfTextExtractorService.extract(fileStorageService.resolve(storedName)));
        return articleRepository.save(article);
    }

    private byte[] buildPdf(String title, String body) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 15);
                content.newLineAtOffset(60, 740);
                content.showText(title);
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                content.setLeading(16);
                content.newLineAtOffset(0, -32);
                for (String line : body.strip().split("\n")) {
                    content.showText(line.strip());
                    content.newLine();
                }
                content.endText();
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сформировать демонстрационный PDF", e);
        }
    }
}