package model;

import validator.UserValidator;

import java.util.Comparator;
import java.util.Objects;

public final class User implements Comparable<User> {
    public static final String MALE = UserValidator.MALE;
    public static final String FEMALE = UserValidator.FEMALE;

    public static final Comparator<User> BY_ALL_FIELDS = User::compareTo;
    public static final Comparator<User> BY_AGE =
            (first, second) -> Integer.compare(first.age, second.age);

    private final String nickname;
    private final String gender;
    private final int age;

    private User(Builder builder) {
        this.nickname = UserValidator.validateNickname(builder.nickname);
        this.gender = UserValidator.validateGender(builder.gender);
        this.age = UserValidator.validateAge(builder.age);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getNickname() {
        return nickname;
    }

    public String getGender() {
        return gender;
    }

    public boolean isMale() {
        return MALE.equals(gender);
    }

    public int getAge() {
        return age;
    }

    // Сравниваем следующее поле, только если предыдущие совпали.
    @Override
    public int compareTo(User other) {
        int result = nickname.compareTo(other.nickname);
        if (result != 0) {
            return result;
        }

        // При одинаковых никнеймах мужчины идут первыми.
        result = other.gender.compareTo(gender);
        if (result != 0) {
            return result;
        }

        return Integer.compare(age, other.age);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof User)) {
            return false;
        }
        User other = (User) obj;
        return age == other.age && gender.equals(other.gender) && nickname.equals(other.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nickname, gender, age);
    }

    @Override
    public String toString() {
        return "User{nickname='" + nickname + "', gender=" + gender + ", age=" + age + "}";
    }

    public static final class Builder {
        private String nickname;
        private String gender;
        // null означает, что возраст не указали. Ноль допустим.
        private Integer age;

        public Builder nickname(String nickname) {
            this.nickname = nickname;
            return this;
        }

        public Builder gender(String gender) {
            this.gender = gender;
            return this;
        }

        // Поддерживаем и булевы значения для совместимости со старым вводом.
        public Builder male(boolean male) {
            return gender(male ? MALE : FEMALE);
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public User build() {
            if (age == null) {
                throw new IllegalArgumentException("Укажите возраст");
            }
            return new User(this);
        }
    }
}
