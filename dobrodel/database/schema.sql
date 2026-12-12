-- Application schema from the diploma dump; no source rows.
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TYPE achievement_type AS ENUM ('КОЛИЧЕСТВО_ПРОЕКТОВ', 'СУММА_БАЛЛОВ', 'ПРОЕКТЫ_ПО_КАТЕГОРИЯМ');

CREATE TYPE organization_status AS ENUM ('ОЖИДАЕТ', 'ПОДТВЕРЖДЕНА', 'ОТКАЗАНО');

CREATE TYPE project_status AS ENUM ('В_ПРОЦЕССЕ', 'ОЖИДАЕТСЯ', 'ПРОШЕЛ', 'ОТМЕНЕН');

CREATE TYPE registration_status AS ENUM ('ОЖИДАЕТСЯ', 'ПОДТВЕРЖДЕН', 'ОТМЕНЕН', 'ПРОСРОЧЕН');

CREATE TYPE transaction_type AS ENUM ('РЕГИСТРАЦИЯ', 'ПОСЕЩЕНИЕ', 'НАГРАДА', 'ДРУГОЕ');

CREATE TYPE user_role AS ENUM ('ВОЛОНТЕР', 'ОРГАНИЗАТОР', 'МОДЕРАТОР', 'АДМИНИСТРАТОР');

CREATE FUNCTION "award_achievement_points" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
  INSERT INTO point_transactions (
    user_id,
    amount,
    type,
    description,
    created_at
  ) VALUES (
    NEW.user_id,
    50,
    ''ДРУГОЕ'',
    ''Получение достижения: '' || 
    (SELECT name FROM achievements WHERE id = NEW.achievement_id),
    CURRENT_TIMESTAMP
  );
  
  RETURN NEW;
END;
';

CREATE FUNCTION "award_points_for_attendance" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    reg_record RECORD;
    duration_hours INTEGER;
    points_amount INTEGER;
BEGIN
    -- Проверяем, что статус проекта изменился на ''ПРОШЕЛ''
    IF NEW.status = ''ПРОШЕЛ'' AND OLD.status <> ''ПРОШЕЛ'' THEN
        -- Перебираем все подтвержденные регистрации для проекта
        FOR reg_record IN 
            SELECT * 
            FROM registrations 
            WHERE project_id = NEW.id 
              AND status = ''ПОДТВЕРЖДЕН''
        LOOP
            -- Проверяем, не начислялись ли баллы ранее
            IF NOT EXISTS (
                SELECT 1 
                FROM point_transactions 
                WHERE user_id = reg_record.user_id 
                  AND type = ''ПОСЕЩЕНИЕ'' 
                  AND description LIKE ''%Проект ID='' || NEW.id || ''%''
            ) THEN
                -- Вычисляем длительность проекта в часах
                duration_hours := EXTRACT(EPOCH FROM (NEW.end_date - NEW.start_date)) / 3600;
                
                -- Рассчитываем баллы: 150 + 25 * часы
                points_amount := 150 + (duration_hours * 25);
                
                -- Создаем транзакцию
                INSERT INTO point_transactions (
                    user_id, 
                    amount, 
                    type, 
                    description, 
                    created_at
                ) VALUES (
                    reg_record.user_id,
                    points_amount,
                    ''ПОСЕЩЕНИЕ'',
                    ''Посещение мероприятия: '' || NEW.title ,
                    CURRENT_TIMESTAMP
                );
            END IF;
        END LOOP;
    END IF;
    
    RETURN NEW;
END;
';

CREATE FUNCTION "award_review_points" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
  -- Проверка уникальности отзыва на проект
  IF NOT EXISTS (
    SELECT 1 FROM project_reviews 
    WHERE user_id = NEW.user_id 
      AND project_id = NEW.project_id
      AND id != NEW.id -- Для случаев редактирования
  ) THEN
    INSERT INTO point_transactions (
      user_id,
      amount,
      type,
      description,
      created_at
    ) VALUES (
      NEW.user_id,
      50,
      ''ДРУГОЕ'',
      ''Отзыв на проект: '' || 
      (SELECT title FROM projects WHERE id = NEW.project_id),
      CURRENT_TIMESTAMP
    );
  END IF;
  
  RETURN NEW;
END;
';

CREATE FUNCTION "cancel_empty_projects" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
    IF NEW.status NOT IN (''ОТМЕНЕН'', ''ПРОШЕЛ'') 
       AND NEW.start_date <= CURRENT_TIMESTAMP
       AND NOT EXISTS (
           SELECT 1 FROM registrations 
           WHERE project_id = NEW.id 
           AND status = ''ПОДТВЕРЖДЕН''
       ) THEN
        
        NEW.status := ''ОТМЕНЕН'';
        
        UPDATE registrations
        SET status = ''ОТМЕНЕН''
        WHERE project_id = NEW.id
        AND status IN (''ОЖИДАЕТСЯ'', ''ПРОСРОЧЕН'');
    END IF;
    
    RETURN NEW;
END;
';

CREATE FUNCTION "check_achievements_on_project_completion" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    user_record RECORD;
    achievement_record RECORD;
BEGIN
    -- Проверяем переход проекта в статус ПРОШЕЛ
    IF NEW.status = ''ПРОШЕЛ'' AND OLD.status <> ''ПРОШЕЛ'' THEN
        -- Для каждого участника проекта
        FOR user_record IN
            SELECT r.user_id
            FROM registrations r
            WHERE r.project_id = NEW.id
              AND r.status = ''ПОДТВЕРЖДЕН''
        LOOP
            -- Проверка достижений по количеству проектов
            FOR achievement_record IN
                SELECT * FROM achievements
                WHERE type = ''КОЛИЧЕСТВО_ПРОЕКТОВ''
            LOOP
                PERFORM check_general_achievements_for_user(
                    user_record.user_id, 
                    achievement_record
                );
            END LOOP;

            -- Проверка достижений по категориям
            FOR achievement_record IN
                SELECT a.*, c.name as category_name
                FROM achievements a
                JOIN categories c ON a.criteria->>''category'' = c.name
                WHERE a.type = ''ПРОЕКТЫ_ПО_КАТЕГОРИЯМ''
                  AND c.id = NEW.category_id
            LOOP
                PERFORM check_category_achievements_for_user(
                    user_record.user_id,
                    achievement_record,
                    NEW.category_id
                );
            END LOOP;

            -- Проверка комбинированных достижений
            FOR achievement_record IN
                SELECT * FROM achievements
                WHERE type = ''КОМБИНИРОВАННЫЕ''
            LOOP
                PERFORM check_combined_achievements_for_user(
                    user_record.user_id,
                    achievement_record
                );
            END LOOP;
        END LOOP;
    END IF;
    
    RETURN NEW;
END;
';

CREATE FUNCTION "check_category_achievements" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    user_id_val INTEGER;
    category_name_val TEXT;
    completed_count INTEGER;
    achievement_record RECORD;
BEGIN
    -- Определяем user_id в зависимости от события
    IF TG_TABLE_NAME = ''registrations'' THEN
        user_id_val := NEW.user_id;
        -- Получаем категорию проекта
        SELECT c.name INTO category_name_val
        FROM projects p
        JOIN categories c ON p.category_id = c.id
        WHERE p.id = NEW.project_id;
    ELSE
        -- Для других событий (если будут)
        RETURN NULL;
    END IF;

    -- Проверяем только если статус подтвержден
    IF NEW.status = ''ПОДТВЕРЖДЕН'' THEN
        -- Для каждого типа достижения по категориям
        FOR achievement_record IN 
            SELECT * FROM achievements 
            WHERE type = ''ПРОЕКТЫ_ПО_КАТЕГОРИЯМ'' 
            AND criteria->>''category'' = category_name_val
        LOOP
            -- Получаем количество завершенных проектов в этой категории
            SELECT COUNT(*) INTO completed_count
            FROM registrations r
            JOIN projects p ON r.project_id = p.id
            JOIN categories c ON p.category_id = c.id
            WHERE r.user_id = user_id_val 
            AND r.status = ''ПОДТВЕРЖДЕН''
            AND c.name = category_name_val;

            -- Проверяем, выполнены ли условия для достижения
            IF completed_count >= (achievement_record.criteria->>''required_count'')::INTEGER THEN
                -- Проверяем, нет ли уже такого достижения у пользователя
                IF NOT EXISTS (
                    SELECT 1 FROM user_achievements 
                    WHERE user_id = user_id_val 
                    AND achievement_id = achievement_record.id
                ) THEN
                    -- Назначаем достижение
                    INSERT INTO user_achievements (user_id, achievement_id)
                    VALUES (user_id_val, achievement_record.id);
                    
                    -- Добавляем запись в прогресс
                    INSERT INTO achievement_progress (user_id, achievement_id, current_count)
                    VALUES (user_id_val, achievement_record.id, completed_count)
                    ON CONFLICT (user_id, achievement_id) DO UPDATE
                    SET current_count = completed_count, last_updated = CURRENT_TIMESTAMP;
                END IF;
            END IF;
        END LOOP;
    END IF;
    
    RETURN NULL;
END;
';

CREATE FUNCTION "check_category_achievements_for_user" (IN "input_user_id" integer, IN "achievement_record" record, IN "input_category_id" integer) RETURNS void LANGUAGE plpgsql AS '
DECLARE
    completed_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO completed_count
    FROM registrations r
    JOIN projects p ON r.project_id = p.id
    WHERE r.user_id = input_user_id 
      AND r.status = ''ПОДТВЕРЖДЕН''
      AND p.status = ''ПРОШЕЛ''
      AND p.category_id = input_category_id;  -- Используем переименованный параметр

    IF completed_count >= (achievement_record.criteria->>''required_count'')::INTEGER THEN
        INSERT INTO user_achievements (user_id, achievement_id)
        VALUES (input_user_id, achievement_record.id)
        ON CONFLICT (user_id, achievement_id) DO NOTHING;
        
        INSERT INTO achievement_progress (user_id, achievement_id, current_count)
        VALUES (input_user_id, achievement_record.id, completed_count)
        ON CONFLICT (user_id, achievement_id) DO UPDATE
        SET 
            current_count = EXCLUDED.current_count,
            last_updated = CURRENT_TIMESTAMP;
    END IF;
END;
';

CREATE FUNCTION "check_combined_achievements" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    user_id_val INTEGER;
    category_count INTEGER;
    achievement_record RECORD;
BEGIN
    -- Определяем user_id в зависимости от события
    IF TG_TABLE_NAME = ''registrations'' THEN
        user_id_val := NEW.user_id;
    ELSE
        RETURN NULL;
    END IF;

    -- Проверяем только если статус подтвержден
    IF NEW.status = ''ПОДТВЕРЖДЕН'' THEN
        -- Для каждого комбинированного достижения
        FOR achievement_record IN 
            SELECT * FROM achievements 
            WHERE type = ''КОМБИНИРОВАННЫЕ''
        LOOP
            -- Получаем количество уникальных категорий с завершенными проектами
            SELECT COUNT(DISTINCT c.name) INTO category_count
            FROM registrations r
            JOIN projects p ON r.project_id = p.id
            JOIN categories c ON p.category_id = c.id
            WHERE r.user_id = user_id_val AND r.status = ''ПОДТВЕРЖДЕН'';

            -- Проверяем условие
            IF category_count >= (achievement_record.criteria->>''required_categories'')::INTEGER THEN
                -- Проверяем, нет ли уже такого достижения у пользователя
                IF NOT EXISTS (
                    SELECT 1 FROM user_achievements 
                    WHERE user_id = user_id_val 
                    AND achievement_id = achievement_record.id
                ) THEN
                    -- Назначаем достижение
                    INSERT INTO user_achievements (user_id, achievement_id)
                    VALUES (user_id_val, achievement_record.id);
                END IF;
            END IF;
        END LOOP;
    END IF;
    
    RETURN NULL;
END;
';

CREATE FUNCTION "check_combined_achievements_for_user" (IN "user_id" integer, IN "achievement" record) RETURNS void LANGUAGE plpgsql AS '
DECLARE
    category_count INTEGER;
BEGIN
    SELECT COUNT(DISTINCT p.category_id) INTO category_count
    FROM registrations r
    JOIN projects p ON r.project_id = p.id
    WHERE r.user_id = check_combined_achievements_for_user.user_id
      AND r.status = ''ПОДТВЕРЖДЕН''
      AND p.status = ''ПРОШЕЛ'';

    IF category_count >= (achievement.criteria->>''required_categories'')::INTEGER THEN
        INSERT INTO user_achievements (user_id, achievement_id)
        VALUES (user_id, achievement.id)
        ON CONFLICT DO NOTHING;
    END IF;
END;
';

CREATE FUNCTION "check_general_achievements" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    user_id_val INTEGER;
    total_projects INTEGER;
    achievement_record RECORD;
BEGIN
    -- Определяем user_id в зависимости от события
    IF TG_TABLE_NAME = ''registrations'' THEN
        user_id_val := NEW.user_id;
    ELSE
        RETURN NULL;
    END IF;

    -- Проверяем только если статус подтвержден
    IF NEW.status = ''ПОДТВЕРЖДЕН'' THEN
        -- Получаем общее количество завершенных проектов
        SELECT COUNT(*) INTO total_projects
        FROM registrations
        WHERE user_id = user_id_val AND status = ''ПОДТВЕРЖДЕН'';

        -- Для каждого общего достижения
        FOR achievement_record IN 
            SELECT * FROM achievements 
            WHERE type = ''КОЛИЧЕСТВО_ПРОЕКТОВ''
        LOOP
            -- Проверяем условие
            IF total_projects >= (achievement_record.criteria->>''total_required'')::INTEGER THEN
                -- Проверяем, нет ли уже такого достижения у пользователя
                IF NOT EXISTS (
                    SELECT 1 FROM user_achievements 
                    WHERE user_id = user_id_val 
                    AND achievement_id = achievement_record.id
                ) THEN
                    -- Назначаем достижение
                    INSERT INTO user_achievements (user_id, achievement_id)
                    VALUES (user_id_val, achievement_record.id);
                END IF;
            END IF;
        END LOOP;
    END IF;
    
    RETURN NULL;
END;
';

CREATE FUNCTION "check_general_achievements_for_user" (IN "p_user_id" integer, IN "p_achievement" record) RETURNS void LANGUAGE plpgsql AS '
DECLARE
    v_total_projects INTEGER;      -- Локальная переменная
BEGIN
    -- Считаем общее количество завершенных проектов
    SELECT COUNT(*) INTO v_total_projects
    FROM registrations r
    JOIN projects p ON r.project_id = p.id
    WHERE r.user_id = p_user_id
      AND r.status = ''ПОДТВЕРЖДЕН''
      AND p.status = ''ПРОШЕЛ'';

    -- Если условие выполнено
    IF v_total_projects >= (p_achievement.criteria->>''total_required'')::INTEGER THEN
        -- Добавляем достижение
        INSERT INTO user_achievements (user_id, achievement_id)
        VALUES (p_user_id, p_achievement.id)
        ON CONFLICT DO NOTHING;

        -- Обновляем прогресс
        INSERT INTO achievement_progress 
            (user_id, achievement_id, current_count)
        VALUES 
            (p_user_id, p_achievement.id, v_total_projects)
        ON CONFLICT (user_id, achievement_id) 
        DO UPDATE SET
            current_count = EXCLUDED.current_count,
            last_updated = CURRENT_TIMESTAMP;
    END IF;
END;
';

CREATE FUNCTION "check_reward_availability" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
    -- Блокируем строку в rewards для обновления
    PERFORM 1 
    FROM rewards 
    WHERE id = NEW.reward_id 
    FOR UPDATE;

    -- Проверяем доступное количество
    IF (SELECT count FROM rewards WHERE id = NEW.reward_id) < 1 THEN
        RAISE EXCEPTION ''Награда % недоступна (закончилась)'', NEW.reward_id;
    END IF;

    -- Уменьшаем количество
    UPDATE rewards 
    SET count = count - 1 
    WHERE id = NEW.reward_id;

    RETURN NEW;
END;
';

CREATE FUNCTION "create_certificates" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
  IF NEW.status = ''ПРОШЕЛ'' AND OLD.status <> ''ПРОШЕЛ'' THEN
    INSERT INTO certificates (user_id, project_id, created_at)
    SELECT 
      r.user_id, 
      NEW.id, 
      CURRENT_TIMESTAMP
    FROM registrations r
    WHERE r.project_id = NEW.id 
      AND r.status = ''ПОДТВЕРЖДЕН''
      AND NOT EXISTS (
        SELECT 1 FROM certificates c 
        WHERE c.project_id = NEW.id 
          AND c.user_id = r.user_id
      );
  END IF;
  RETURN NEW;
END;
';

CREATE FUNCTION "create_reward_transaction" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    reward_points INTEGER;
BEGIN
    SELECT required_points INTO reward_points 
    FROM rewards WHERE id = NEW.reward_id;

    INSERT INTO point_transactions (
        user_id,
        amount,
        type,
        description,
        created_at
    ) VALUES (
        NEW.user_id,
        reward_points,
        ''НАГРАДА'',
        ''Покупка награды: '' || (SELECT name FROM rewards WHERE id = NEW.reward_id),
        CURRENT_TIMESTAMP -- Всегда устанавливаем текущее время
    );

    RETURN NEW;
END;
';

CREATE FUNCTION "create_welcome_points" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
    -- Добавляем проверку роли
    IF NEW.role = ''ВОЛОНТЕР'' THEN
        INSERT INTO point_transactions (
            user_id,
            amount,
            type,
            description,
            created_at
        ) VALUES (
            NEW.id,
            250,
            ''РЕГИСТРАЦИЯ'',
            ''Бонус за регистрацию'',
            CURRENT_TIMESTAMP
        );
    END IF;
    
    RETURN NEW;
END;
';

CREATE FUNCTION "generate_custom_code" () RETURNS varchar LANGUAGE plpgsql AS '
DECLARE
    generated_code  VARCHAR(12);
    allowed_chars TEXT := ''ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'';
    random_bytes BYTEA;
    i INT;
BEGIN
    LOOP
        random_bytes := gen_random_bytes(12);
        generated_code := '''';

        FOR i IN 1..12 LOOP
            generated_code := generated_code || SUBSTRING(
                allowed_chars,
                (get_byte(random_bytes, i - 1) % LENGTH(allowed_chars)) + 1,
                1
            );
        END LOOP;

        IF NOT EXISTS (SELECT 1 FROM registrations WHERE code = generated_code) THEN
            RETURN generated_code;
        END IF;
    END LOOP;
END;
';

CREATE FUNCTION "set_registration_code" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
    NEW.code := public.generate_custom_code();
    RETURN NEW;
END;
';

CREATE FUNCTION "update_achievement_progress" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
  -- Категорийные достижения (UPSERT)
  WITH category_counts AS (
    SELECT 
      r.user_id,
      a.id AS achievement_id,
      COUNT(*) AS new_count
    FROM registrations r
    JOIN projects p ON r.project_id = p.id
    JOIN achievements a ON a.type = ''ПРОЕКТЫ_ПО_КАТЕГОРИЯМ''
    JOIN categories c ON c.name = (a.criteria->>''category'')::text
      AND p.category_id = c.id
    WHERE 
      r.status = ''ПОДТВЕРЖДЕН'' 
      AND p.status = ''ПРОШЕЛ''
    GROUP BY r.user_id, a.id
  )
  INSERT INTO achievement_progress (user_id, achievement_id, current_count)
  SELECT user_id, achievement_id, new_count
  FROM category_counts
  ON CONFLICT (user_id, achievement_id) 
  DO UPDATE SET current_count = EXCLUDED.current_count;

  -- Общие достижения (UPSERT)
  WITH total_counts AS (
    SELECT 
      r.user_id,
      a.id AS achievement_id,
      COUNT(*) AS new_count
    FROM registrations r
    JOIN projects p ON r.project_id = p.id
    JOIN achievements a ON a.type = ''КОЛИЧЕСТВО_ПРОЕКТОВ''
    WHERE 
      r.status = ''ПОДТВЕРЖДЕН'' 
      AND p.status = ''ПРОШЕЛ''
    GROUP BY r.user_id, a.id
  )
  INSERT INTO achievement_progress (user_id, achievement_id, current_count)
  SELECT user_id, achievement_id, new_count
  FROM total_counts
  ON CONFLICT (user_id, achievement_id) 
  DO UPDATE SET current_count = EXCLUDED.current_count;

  RETURN NEW;
END;
';

CREATE FUNCTION "update_expired_registrations" () RETURNS trigger LANGUAGE plpgsql AS '
BEGIN
  UPDATE registrations r
  SET status = ''ПРОСРОЧЕН''
  FROM projects p
  WHERE r.project_id = p.id
    AND p.end_date < CURRENT_TIMESTAMP
    AND r.status NOT IN (''ПОДТВЕРЖДЕН'', ''ОТМЕНЕН'');
  RETURN NULL;
END;
';

CREATE FUNCTION "update_user_points" () RETURNS trigger LANGUAGE plpgsql AS '
DECLARE
    delta INTEGER;
BEGIN
    IF TG_OP = ''INSERT'' THEN
        IF NEW.type = ''НАГРАДА'' THEN
            delta := -NEW.amount;
        ELSE
            delta := NEW.amount;
        END IF;

        UPDATE users
        SET points = points + delta
        WHERE id = NEW.user_id;

    ELSIF TG_OP = ''DELETE'' THEN
        IF OLD.type = ''НАГРАДА'' THEN
            delta := OLD.amount;
        ELSE
            delta := -OLD.amount;
        END IF;

        UPDATE users
        SET points = points + delta
        WHERE id = OLD.user_id;
    END IF;

    RETURN NULL;
END;
';

CREATE TABLE "public"."achievement_progress" (
    "user_id" integer NOT NULL,
    "achievement_id" integer NOT NULL,
    "current_count" integer DEFAULT '0' NOT NULL,
    "last_updated" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "achievement_progress_pkey" PRIMARY KEY ("user_id", "achievement_id")
) WITH (oids = false);

CREATE SEQUENCE achievements_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."achievements" (
    "id" integer DEFAULT nextval('achievements_id_seq') NOT NULL,
    "name" character varying(100) NOT NULL,
    "description" text NOT NULL,
    "image_url" text NOT NULL,
    "type" achievement_type NOT NULL,
    "criteria" jsonb NOT NULL,
    CONSTRAINT "achievements_name_key" UNIQUE ("name"),
    CONSTRAINT "achievements_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE categories_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."categories" (
    "id" integer DEFAULT nextval('categories_id_seq') NOT NULL,
    "name" character varying(50) NOT NULL,
    "description" text,
    CONSTRAINT "categories_name_key" UNIQUE ("name"),
    CONSTRAINT "categories_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE certificates_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."certificates" (
    "id" integer DEFAULT nextval('certificates_id_seq') NOT NULL,
    "user_id" integer NOT NULL,
    "project_id" integer NOT NULL,
    "file_url" text,
    "created_at" timestamp DEFAULT now(),
    CONSTRAINT "certificates_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE fsm_data_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."fsm_data" (
    "id" integer DEFAULT nextval('fsm_data_id_seq') NOT NULL,
    "bot_id" bigint NOT NULL,
    "chat_id" bigint NOT NULL,
    "user_id" bigint NOT NULL,
    "data" jsonb,
    CONSTRAINT "fsm_data_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "fsm_data_unique" UNIQUE ("bot_id", "chat_id", "user_id")
) WITH (oids = false);

CREATE SEQUENCE fsm_states_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."fsm_states" (
    "id" integer DEFAULT nextval('fsm_states_id_seq') NOT NULL,
    "bot_id" bigint NOT NULL,
    "chat_id" bigint NOT NULL,
    "user_id" bigint NOT NULL,
    "state" character varying(255),
    CONSTRAINT "fsm_state_unique" UNIQUE ("bot_id", "chat_id", "user_id"),
    CONSTRAINT "fsm_states_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE locations_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."locations" (
    "id" integer DEFAULT nextval('locations_id_seq') NOT NULL,
    "address" text NOT NULL,
    "geom" geometry(Point,4326),
    CONSTRAINT "locations_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE INDEX "idx_locations_geom" ON "public"."locations" USING btree ("geom");

CREATE SEQUENCE organizations_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."organizations" (
    "id" integer DEFAULT nextval('organizations_id_seq') NOT NULL,
    "name" character varying(100) NOT NULL,
    "description" text NOT NULL,
    "contact_phone" character varying(20),
    "contact_email" character varying(100),
    "documents" text[] NOT NULL,
    "status" organization_status DEFAULT 'ОЖИДАЕТ' NOT NULL,
    "created_by" integer NOT NULL,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT "organizations_contact_email_key" UNIQUE ("contact_email"),
    CONSTRAINT "organizations_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE password_reset_codes_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."password_reset_codes" (
    "id" integer DEFAULT nextval('password_reset_codes_id_seq') NOT NULL,
    "phone" character varying(20) NOT NULL,
    "code" character varying(6) NOT NULL,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    "expires_at" timestamptz NOT NULL,
    "used" boolean DEFAULT false NOT NULL,
    CONSTRAINT "password_reset_codes_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE point_transactions_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."point_transactions" (
    "id" integer DEFAULT nextval('point_transactions_id_seq') NOT NULL,
    "user_id" integer NOT NULL,
    "amount" integer NOT NULL,
    "type" transaction_type NOT NULL,
    "description" text,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "point_transactions_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE INDEX "idx_transactions_user" ON "public"."point_transactions" USING btree ("user_id");

CREATE TRIGGER "trg_point_transactions_after" AFTER DELETE OR INSERT ON "public"."point_transactions" FOR EACH ROW EXECUTE FUNCTION update_user_points();

CREATE SEQUENCE project_reviews_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."project_reviews" (
    "id" integer DEFAULT nextval('project_reviews_id_seq') NOT NULL,
    "project_id" integer NOT NULL,
    "user_id" integer NOT NULL,
    "rating" smallint NOT NULL,
    "comment" text,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    "is_visible" boolean NOT NULL,
    CONSTRAINT "project_reviews_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "project_reviews_rating_check" CHECK (((rating >= 1) AND (rating <= 5)))
) WITH (oids = false);

CREATE TRIGGER "trg_after_review" AFTER INSERT ON "public"."project_reviews" FOR EACH ROW EXECUTE FUNCTION award_review_points();

CREATE TABLE "public"."project_tags" (
    "project_id" integer NOT NULL,
    "tag_id" integer NOT NULL,
    CONSTRAINT "project_tags_pkey" PRIMARY KEY ("project_id", "tag_id")
) WITH (oids = false);

CREATE SEQUENCE projects_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."projects" (
    "id" integer DEFAULT nextval('projects_id_seq') NOT NULL,
    "title" character varying(255) NOT NULL,
    "description" text NOT NULL,
    "category_id" integer,
    "location_id" integer,
    "start_date" timestamptz NOT NULL,
    "end_date" timestamptz NOT NULL,
    "status" project_status NOT NULL,
    "min_age" integer,
    "organizer_id" integer,
    "organization_id" integer,
    "max_participants" integer DEFAULT '0' NOT NULL,
    "image_url" character varying(250),
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "projects_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "projects_check" CHECK ((end_date > start_date)),
    CONSTRAINT "projects_max_participants_check" CHECK ((max_participants > 0)),
    CONSTRAINT "projects_min_age_check" CHECK ((((min_age >= 14) AND (min_age <= 100)) OR (min_age IS NULL)))
) WITH (oids = false);

CREATE INDEX "idx_projects_category" ON "public"."projects" USING btree ("category_id");

CREATE INDEX "idx_projects_dates" ON "public"."projects" USING btree ("start_date", "end_date");

CREATE INDEX "idx_projects_organizer" ON "public"."projects" USING btree ("organizer_id");

CREATE TRIGGER "trg_check_project_expiry" AFTER INSERT OR UPDATE ON "public"."projects" FOR EACH ROW EXECUTE FUNCTION update_expired_registrations();

CREATE TRIGGER "trg_cancel_empty_projects" BEFORE INSERT OR UPDATE ON "public"."projects" FOR EACH ROW EXECUTE FUNCTION cancel_empty_projects();

CREATE TRIGGER "trg_award_points_after_project_completion" AFTER UPDATE ON "public"."projects" FOR EACH ROW EXECUTE FUNCTION award_points_for_attendance();

CREATE TRIGGER "trg_check_achievements_after_project_completion" AFTER UPDATE ON "public"."projects" FOR EACH ROW EXECUTE FUNCTION check_achievements_on_project_completion();

CREATE TRIGGER "trg_create_certificates" AFTER UPDATE ON "public"."projects" FOR EACH ROW EXECUTE FUNCTION create_certificates();

CREATE TRIGGER "trg_update_progress" AFTER UPDATE ON "public"."projects" FOR EACH ROW EXECUTE FUNCTION update_achievement_progress();

CREATE SEQUENCE registrations_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."registrations" (
    "id" integer DEFAULT nextval('registrations_id_seq') NOT NULL,
    "user_id" integer,
    "project_id" integer,
    "registration_date" timestamptz DEFAULT CURRENT_TIMESTAMP,
    "code" character varying(12) DEFAULT 'generate_custom_code()',
    "status" registration_status DEFAULT 'ОЖИДАЕТСЯ' NOT NULL,
    "confirmed_at" timestamptz,
    CONSTRAINT "registrations_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "registrations_user_id_project_id_key" UNIQUE ("user_id", "project_id")
) WITH (oids = false);

CREATE INDEX "idx_registrations_user" ON "public"."registrations" USING btree ("user_id");

CREATE TRIGGER "before_insert_registration" BEFORE INSERT ON "public"."registrations" FOR EACH ROW EXECUTE FUNCTION set_registration_code();

CREATE SEQUENCE rewards_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."rewards" (
    "id" integer DEFAULT nextval('rewards_id_seq') NOT NULL,
    "name" character varying(100) NOT NULL,
    "description" text NOT NULL,
    "image_url" text NOT NULL,
    "required_points" integer NOT NULL,
    "count" integer NOT NULL,
    CONSTRAINT "rewards_name_key" UNIQUE ("name"),
    CONSTRAINT "rewards_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "rewards_count_non_negative" CHECK ((count >= 0)),
    CONSTRAINT "rewards_required_points_check" CHECK ((required_points > 0))
) WITH (oids = false);

CREATE SEQUENCE tags_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."tags" (
    "id" integer DEFAULT nextval('tags_id_seq') NOT NULL,
    "name" character varying(50) NOT NULL,
    CONSTRAINT "tags_name_key" UNIQUE ("name"),
    CONSTRAINT "tags_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE ticket_messages_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."ticket_messages" (
    "id" integer DEFAULT nextval('ticket_messages_id_seq') NOT NULL,
    "ticket_id" integer NOT NULL,
    "user_id" integer NOT NULL,
    "message" text NOT NULL,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "ticket_messages_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE tickets_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."tickets" (
    "id" integer DEFAULT nextval('tickets_id_seq') NOT NULL,
    "user_id" integer NOT NULL,
    "is_open" boolean DEFAULT true NOT NULL,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    "updated_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "tickets_pkey" PRIMARY KEY ("id")
) WITH (oids = false);

CREATE SEQUENCE tokens_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."tokens" (
    "id" integer DEFAULT nextval('tokens_id_seq') NOT NULL,
    "token" character varying NOT NULL,
    "user_id" integer NOT NULL,
    "expires_at" timestamptz NOT NULL,
    "is_revoked" boolean DEFAULT false NOT NULL,
    CONSTRAINT "tokens_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "tokens_token_key" UNIQUE ("token")
) WITH (oids = false);

CREATE TABLE "public"."user_achievements" (
    "user_id" integer NOT NULL,
    "achievement_id" integer NOT NULL,
    "awarded_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "user_achievements_pkey" PRIMARY KEY ("user_id", "achievement_id")
) WITH (oids = false);

CREATE TRIGGER "trg_after_achievement" AFTER INSERT ON "public"."user_achievements" FOR EACH ROW EXECUTE FUNCTION award_achievement_points();

CREATE TABLE "public"."user_favorite_projects" (
    "user_id" integer NOT NULL,
    "project_id" integer NOT NULL,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "user_favorite_projects_pkey" PRIMARY KEY ("user_id", "project_id")
) WITH (oids = false);

CREATE SEQUENCE user_reviews_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."user_reviews" (
    "id" integer DEFAULT nextval('user_reviews_id_seq') NOT NULL,
    "organizer_id" integer NOT NULL,
    "volunteer_id" integer NOT NULL,
    "rating" integer NOT NULL,
    "comment" text,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    "is_visible" boolean DEFAULT false NOT NULL,
    CONSTRAINT "user_reviews_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "user_reviews_rating_check" CHECK (((rating >= 1) AND (rating <= 5)))
) WITH (oids = false);

CREATE TABLE "public"."user_rewards" (
    "user_id" integer NOT NULL,
    "reward_id" integer NOT NULL,
    "redeemed_at" timestamptz,
    CONSTRAINT "user_rewards_pkey" PRIMARY KEY ("user_id", "reward_id")
) WITH (oids = false);

CREATE TRIGGER "trg_after_user_reward" AFTER INSERT ON "public"."user_rewards" FOR EACH ROW EXECUTE FUNCTION create_reward_transaction();

CREATE TRIGGER "trg_before_insert_user_reward" BEFORE INSERT ON "public"."user_rewards" FOR EACH ROW EXECUTE FUNCTION check_reward_availability();

CREATE SEQUENCE users_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 CACHE 1;

CREATE TABLE "public"."users" (
    "id" integer DEFAULT nextval('users_id_seq') NOT NULL,
    "name" character varying(50) NOT NULL,
    "surname" character varying(50) NOT NULL,
    "email" character varying(100),
    "phone" character varying(20) NOT NULL,
    "birth_date" date NOT NULL,
    "password" character varying(255) NOT NULL,
    "role" user_role DEFAULT 'ВОЛОНТЕР' NOT NULL,
    "avatar_url" character varying(255),
    "points" integer DEFAULT '0' NOT NULL,
    "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "users_email_key" UNIQUE ("email"),
    CONSTRAINT "users_phone_key" UNIQUE ("phone"),
    CONSTRAINT "users_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "users_points_check" CHECK ((points >= 0))
) WITH (oids = false);

CREATE TRIGGER "trg_after_user_insert" AFTER INSERT ON "public"."users" FOR EACH ROW EXECUTE FUNCTION create_welcome_points();

ALTER TABLE ONLY "public"."achievement_progress" ADD CONSTRAINT "achievement_progress_achievement_id_fkey" FOREIGN KEY (achievement_id) REFERENCES achievements(id) NOT DEFERRABLE;

ALTER TABLE ONLY "public"."achievement_progress" ADD CONSTRAINT "achievement_progress_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) NOT DEFERRABLE;

ALTER TABLE ONLY "public"."certificates" ADD CONSTRAINT "certificates_project_id_fkey" FOREIGN KEY (project_id) REFERENCES projects(id) NOT DEFERRABLE;

ALTER TABLE ONLY "public"."certificates" ADD CONSTRAINT "certificates_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) NOT DEFERRABLE;

ALTER TABLE ONLY "public"."organizations" ADD CONSTRAINT "organizations_created_by_fkey" FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL NOT DEFERRABLE;

ALTER TABLE ONLY "public"."point_transactions" ADD CONSTRAINT "point_transactions_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."project_reviews" ADD CONSTRAINT "project_reviews_project_id_fkey" FOREIGN KEY (project_id) REFERENCES projects(id) NOT DEFERRABLE;

ALTER TABLE ONLY "public"."project_reviews" ADD CONSTRAINT "project_reviews_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) NOT DEFERRABLE;

ALTER TABLE ONLY "public"."project_tags" ADD CONSTRAINT "project_tags_project_id_fkey" FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."project_tags" ADD CONSTRAINT "project_tags_tag_id_fkey" FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."projects" ADD CONSTRAINT "projects_category_id_fkey" FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."projects" ADD CONSTRAINT "projects_location_id_fkey" FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."projects" ADD CONSTRAINT "projects_organization_id_fkey" FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."projects" ADD CONSTRAINT "projects_organizer_id_fkey" FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."registrations" ADD CONSTRAINT "registrations_project_id_fkey" FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."registrations" ADD CONSTRAINT "registrations_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."ticket_messages" ADD CONSTRAINT "ticket_messages_ticket_id_fkey" FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."tokens" ADD CONSTRAINT "tokens_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_achievements" ADD CONSTRAINT "user_achievements_achievement_id_fkey" FOREIGN KEY (achievement_id) REFERENCES achievements(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_achievements" ADD CONSTRAINT "user_achievements_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_favorite_projects" ADD CONSTRAINT "user_favorite_projects_project_id_fkey" FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_favorite_projects" ADD CONSTRAINT "user_favorite_projects_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_reviews" ADD CONSTRAINT "fk_organizer" FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_reviews" ADD CONSTRAINT "fk_volunteer" FOREIGN KEY (volunteer_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_rewards" ADD CONSTRAINT "user_rewards_reward_id_fkey" FOREIGN KEY (reward_id) REFERENCES rewards(id) ON DELETE CASCADE NOT DEFERRABLE;

ALTER TABLE ONLY "public"."user_rewards" ADD CONSTRAINT "user_rewards_user_id_fkey" FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE NOT DEFERRABLE;
