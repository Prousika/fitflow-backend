CREATE DATABASE fitflow_db;
USE fitflow_db;

-- FitFlow: Gym & Fitness Management System
-- FINAL MySQL 8+ schema (17 tables; Report is a service layer, not a table)

-- 1. USERS: login credentials for Admin, Trainer, Member (Admin = role only)
CREATE TABLE users (
                       id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                       email       VARCHAR(100) NOT NULL UNIQUE,             -- login identifier
                       password    VARCHAR(255) NOT NULL,                    -- BCrypt hash
                       role        ENUM('ADMIN','TRAINER','MEMBER') NOT NULL,
                       status      ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
                       created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. TRAINER: profile (one-to-one with users; email lives in users)
CREATE TABLE trainer (
                         id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                         user_id          BIGINT NOT NULL UNIQUE,
                         name             VARCHAR(100) NOT NULL,
                         specialization   VARCHAR(100),
                         experience_years INT,
                         qualification    VARCHAR(150),
                         salary           DECIMAL(10,2),
                         phone            VARCHAR(15),
                         is_active        BOOLEAN NOT NULL DEFAULT TRUE,       -- soft delete
                         created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 3. MEMBER: profile (one-to-one with users; weight lives in progress_log)
CREATE TABLE member (
                        id                BIGINT AUTO_INCREMENT PRIMARY KEY,
                        user_id           BIGINT NOT NULL UNIQUE,
                        trainer_id        BIGINT NULL,                        -- assigned trainer
                        name              VARCHAR(100) NOT NULL,
                        phone             VARCHAR(15),
                        gender            ENUM('MALE','FEMALE','OTHER'),
                        date_of_birth     DATE,                               -- age is derived from this
                        height_cm         DECIMAL(5,2),
                        emergency_contact VARCHAR(15),
                        is_active         BOOLEAN NOT NULL DEFAULT TRUE,      -- soft delete
                        created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        FOREIGN KEY (user_id)    REFERENCES users(id),
                        FOREIGN KEY (trainer_id) REFERENCES trainer(id)
);

-- 4. MEMBERSHIP_PLAN: Monthly, Quarterly, Half-Yearly, Yearly
CREATE TABLE membership_plan (
                                 id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 plan_name     VARCHAR(50) NOT NULL UNIQUE,
                                 duration_days INT NOT NULL,
                                 price         DECIMAL(10,2) NOT NULL,
                                 description   VARCHAR(255),
                                 is_active     BOOLEAN NOT NULL DEFAULT TRUE,
                                 created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 5. MEMBERSHIP: a member buying a plan
CREATE TABLE membership (
                            id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                            member_id   BIGINT NOT NULL,
                            plan_id     BIGINT NOT NULL,
                            start_date  DATE NOT NULL,
                            end_date    DATE NOT NULL,
                            status      ENUM('ACTIVE','EXPIRED','CANCELLED','FROZEN') NOT NULL DEFAULT 'ACTIVE',
                            created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            FOREIGN KEY (member_id) REFERENCES member(id),
                            FOREIGN KEY (plan_id)   REFERENCES membership_plan(id)
);

-- 6. PAYMENT: linked to the membership purchase/renewal it pays for
CREATE TABLE payment (
                         id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                         member_id        BIGINT NOT NULL,
                         membership_id    BIGINT NOT NULL,
                         amount           DECIMAL(10,2) NOT NULL,
                         payment_method   ENUM('CASH','CARD','UPI','NET_BANKING') NOT NULL,
                         status           ENUM('PENDING','SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'SUCCESS',
                         transaction_ref  VARCHAR(100),
                         transaction_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (member_id)     REFERENCES member(id),
                         FOREIGN KEY (membership_id) REFERENCES membership(id)
);

-- 7. EXERCISE: master list of exercises (prevents duplicate/misspelled names)
CREATE TABLE exercise (
                          id           BIGINT AUTO_INCREMENT PRIMARY KEY,
                          name         VARCHAR(100) NOT NULL UNIQUE,
                          muscle_group VARCHAR(50),                             -- e.g. Chest, Back, Legs
                          equipment    VARCHAR(50),                             -- e.g. Barbell, Dumbbell, None
                          difficulty   ENUM('BEGINNER','INTERMEDIATE','ADVANCED'),
                          instructions TEXT,
                          is_active    BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 8. WORKOUT_TEMPLATE: reusable program created by a trainer
CREATE TABLE workout_template (
                                  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  trainer_id  BIGINT NOT NULL,                          -- created_by
                                  name        VARCHAR(100) NOT NULL,
                                  description VARCHAR(255),
                                  level       ENUM('BEGINNER','INTERMEDIATE','ADVANCED'),
                                  is_active   BOOLEAN NOT NULL DEFAULT TRUE,            -- soft delete
                                  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  FOREIGN KEY (trainer_id) REFERENCES trainer(id)
);

-- 9. WORKOUT_EXERCISE: exercises inside a template (references master exercise)
CREATE TABLE workout_exercise (
                                  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  template_id   BIGINT NOT NULL,
                                  exercise_id   BIGINT NOT NULL,
                                  day_label     VARCHAR(30),                            -- e.g. 'Push Day'
                                  sets          INT NOT NULL,
                                  reps          INT NOT NULL,
                                  rest_seconds  INT,
                                  FOREIGN KEY (template_id) REFERENCES workout_template(id) ON DELETE CASCADE,
                                  FOREIGN KEY (exercise_id) REFERENCES exercise(id)
);

-- 10. ASSIGNED_WORKOUT: template -> member
CREATE TABLE assigned_workout (
                                  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  template_id BIGINT NOT NULL,
                                  member_id   BIGINT NOT NULL,
                                  trainer_id  BIGINT NOT NULL,                          -- assigned_by
                                  start_date  DATE NOT NULL,
                                  end_date    DATE,
                                  status      ENUM('ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
                                  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  FOREIGN KEY (template_id) REFERENCES workout_template(id),
                                  FOREIGN KEY (member_id)   REFERENCES member(id),
                                  FOREIGN KEY (trainer_id)  REFERENCES trainer(id)
);

-- 11. NUTRITION_PLAN: reusable diet plan
CREATE TABLE nutrition_plan (
                                id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                                trainer_id      BIGINT NOT NULL,                      -- created_by
                                name            VARCHAR(100) NOT NULL,
                                description     VARCHAR(255),
                                daily_calories  INT,
                                protein_grams   INT,
                                water_liters    DECIMAL(3,1),
                                is_active       BOOLEAN NOT NULL DEFAULT TRUE,        -- soft delete
                                created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                FOREIGN KEY (trainer_id) REFERENCES trainer(id)
);

-- 12. NUTRITION_MEAL: food items of a plan with nutritional values
CREATE TABLE nutrition_meal (
                                id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                                plan_id     BIGINT NOT NULL,
                                meal_type   ENUM('BREAKFAST','LUNCH','DINNER','SNACK') NOT NULL,
                                food_name   VARCHAR(100) NOT NULL,
                                quantity    VARCHAR(50),                              -- e.g. '2 eggs', '150 g'
                                protein_g   DECIMAL(5,1),
                                carbs_g     DECIMAL(5,1),
                                fat_g       DECIMAL(5,1),
                                calories    INT,
                                FOREIGN KEY (plan_id) REFERENCES nutrition_plan(id) ON DELETE CASCADE
);

-- 13. ASSIGNED_NUTRITION: plan -> member
CREATE TABLE assigned_nutrition (
                                    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    plan_id     BIGINT NOT NULL,
                                    member_id   BIGINT NOT NULL,
                                    trainer_id  BIGINT NOT NULL,                          -- assigned_by
                                    start_date  DATE NOT NULL,
                                    end_date    DATE,
                                    status      ENUM('ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
                                    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    FOREIGN KEY (plan_id)    REFERENCES nutrition_plan(id),
                                    FOREIGN KEY (member_id)  REFERENCES member(id),
                                    FOREIGN KEY (trainer_id) REFERENCES trainer(id)
);

-- 14. FITNESS_CLASS: Yoga, Zumba, HIIT...
CREATE TABLE fitness_class (
                               id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                               trainer_id    BIGINT NOT NULL,                        -- instructor
                               name          VARCHAR(100) NOT NULL,
                               description   VARCHAR(255),
                               class_date    DATE NOT NULL,
                               start_time    TIME NOT NULL,
                               end_time      TIME NOT NULL,
                               capacity      INT NOT NULL,
                               status        ENUM('SCHEDULED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'SCHEDULED',
                               created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (trainer_id) REFERENCES trainer(id)
);

-- 15. CLASS_BOOKING: member books a class
CREATE TABLE class_booking (
                               id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                               class_id      BIGINT NOT NULL,
                               member_id     BIGINT NOT NULL,
                               booking_date  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               status        ENUM('BOOKED','CANCELLED','ATTENDED','NO_SHOW') NOT NULL DEFAULT 'BOOKED',
                               UNIQUE (class_id, member_id),                         -- no double booking
                               FOREIGN KEY (class_id)  REFERENCES fitness_class(id),
                               FOREIGN KEY (member_id) REFERENCES member(id)
);

-- 16. ATTENDANCE: gym visits (duration = check_out - check_in, computed)
CREATE TABLE attendance (
                            id         BIGINT AUTO_INCREMENT PRIMARY KEY,
                            member_id  BIGINT NOT NULL,
                            check_in   DATETIME NOT NULL,
                            check_out  DATETIME NULL,
                            FOREIGN KEY (member_id) REFERENCES member(id)
);

-- 17. PROGRESS_LOG: body measurements over time (weight lives here only)
-- Create the first entry at member registration to keep the starting weight.
CREATE TABLE progress_log (
                              id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                              member_id        BIGINT NOT NULL,
                              trainer_id       BIGINT NULL,                         -- recorded_by (NULL if admin/registration)
                              weight_kg        DECIMAL(5,2) NOT NULL,
                              body_fat_percent DECIMAL(4,1),
                              muscle_mass_kg   DECIMAL(5,2),
                              chest_cm         DECIMAL(5,1),
                              waist_cm         DECIMAL(5,1),
                              arms_cm          DECIMAL(5,1),
                              photo_url        VARCHAR(255),
                              recorded_date    DATE NOT NULL,
                              FOREIGN KEY (member_id)  REFERENCES member(id),
                              FOREIGN KEY (trainer_id) REFERENCES trainer(id)
);

-- Indexes for dashboard/report queries
CREATE INDEX idx_membership_end_date   ON membership(end_date);
CREATE INDEX idx_membership_member     ON membership(member_id, status);
CREATE INDEX idx_attendance_check_in   ON attendance(check_in);
CREATE INDEX idx_payment_date          ON payment(transaction_date);
CREATE INDEX idx_progress_member_date  ON progress_log(member_id, recorded_date);
CREATE INDEX idx_exercise_muscle       ON exercise(muscle_group);