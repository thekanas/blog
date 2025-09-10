-- liquibase formatted sql

-- changeset developer:4 splitStatements:false
-- preConditions onFail:MARK_RAN
-- preCondition-sql-check expectedResult:0 SELECT COUNT(*) FROM users

INSERT INTO users (username, email) VALUES
                                        ('john_doe', 'john.doe@example.com'),
                                        ('jane_smith', 'jane.smith@example.com'),
                                        ('mike_jones', 'mike.jones@example.com'),
                                        ('sarah_wilson', 'sarah.wilson@example.com'),
                                        ('david_brown', 'david.brown@example.com'),
                                        ('emily_davis', 'emily.davis@example.com'),
                                        ('robert_taylor', 'robert.taylor@example.com'),
                                        ('lisa_anderson', 'lisa.anderson@example.com'),
                                        ('peter_clark', 'peter.clark@example.com'),
                                        ('amy_rodriguez', 'amy.rodriguez@example.com');

INSERT INTO tags (name) VALUES
                            ('technology'),
                            ('programming'),
                            ('web development'),
                            ('data science'),
                            ('machine learning'),
                            ('artificial intelligence'),
                            ('cloud computing'),
                            ('cybersecurity'),
                            ('devops'),
                            ('mobile development'),
                            ('database'),
                            ('frontend'),
                            ('backend'),
                            ('javascript'),
                            ('python'),
                            ('java'),
                            ('php'),
                            ('golang'),
                            ('rust'),
                            ('sql');

DO $$
    DECLARE
        user_ids UUID[];
        tag_ids UUID[];
        i INT;
        j INT;
        post_id UUID;
        random_author UUID;
        random_tags INT;
        random_tag_index INT;
    BEGIN
        SELECT array_agg(id) INTO user_ids FROM users;

        SELECT array_agg(id) INTO tag_ids FROM tags;

        FOR i IN 1..500 LOOP
                random_author := user_ids[1 + floor(random() * array_length(user_ids, 1))::INT];

                INSERT INTO posts (title, content, author_id, publication_date)
                VALUES (
                           'Заголовок поста ' || i,
                           'Контент поста ' || i || '. Очень интересный пост на тему...',
                           random_author,
                           CURRENT_TIMESTAMP - (random() * 365 || ' days')::INTERVAL
                       )
                RETURNING id INTO post_id;

                random_tags := 1 + floor(random() * 5)::INT;
                FOR j IN 1..random_tags LOOP
                        random_tag_index := 1 + floor(random() * array_length(tag_ids, 1))::INT;

                        INSERT INTO post_tags (post_id, tag_id)
                        VALUES (post_id, tag_ids[random_tag_index])
                        ON CONFLICT DO NOTHING;
                    END LOOP;
            END LOOP;
    END $$;

DO $$
    DECLARE
        post_ids UUID[];
        user_ids UUID[];
        i INT;
        j INT;
        post_id UUID;
        random_author UUID;
        num_comments INT;
    BEGIN
        SELECT array_agg(id) INTO post_ids FROM posts;

        SELECT array_agg(id) INTO user_ids FROM users;

        FOR i IN 1..array_length(post_ids, 1) LOOP
                post_id := post_ids[i];
                num_comments := 1 + floor(random() * 5)::INT;

                FOR j IN 1..num_comments LOOP
                        random_author := user_ids[1 + floor(random() * array_length(user_ids, 1))::INT];

                        INSERT INTO comments (text, author_id, post_id, comment_date)
                        VALUES (
                                   'Отличный пост! Коментарий ' || j || ' для поста ' || i || '.',
                                   random_author,
                                   post_id,
                                   CURRENT_TIMESTAMP - (random() * 30 || ' days')::INTERVAL
                               );
                    END LOOP;
            END LOOP;
    END $$;