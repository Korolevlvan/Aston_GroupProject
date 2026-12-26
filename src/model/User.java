package model;

import java.util.Comparator;
import java.util.Objects;

public final class User implements Comparable<User> {
    public static final Comparator<User> BY_ALL_FIELDS = User::compareTo;
    public static final Comparator<User> BY_AGE =
            (first, second) -> Integer.compare(first.age, second.age);

    private final String nickname;
    private final boolean male;
    private final int age;

    private User(Builder builder) {
        this.nickname = builder.nickname.trim();
        this.male = builder.male;
        this.age = builder.age;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getNickname() {
        return nickname;
    }

    public boolean isMale() {
        return male;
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
        result = Boolean.compare(other.male, male);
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
        return age == other.age && male == other.male && nickname.equals(other.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nickname, male, age);
    }

    @Override
    public String toString() {
        String gender = male ? "MALE" : "FEMALE";
        return "User{nickname='" + nickname + "', gender=" + gender + ", age=" + age + "}";
    }

    public static final class Builder {
        private String nickname;
        // null означает, что поле пропущено. Значения false и 0 допустимы.
        private Boolean male;
        private Integer age;

        public Builder nickname(String nickname) {
            this.nickname = nickname;
            return this;
        }

        // true — мужской пол, false — женский.
        public Builder male(boolean male) {
            this.male = male;
            return this;
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public User build() {
            if (nickname == null || nickname.trim().isEmpty()) {
                throw new IllegalArgumentException("Укажите непустой никнейм");
            }
            if (male == null) {
                throw new IllegalArgumentException("Укажите пол");
            }
            if (age == null) {
                throw new IllegalArgumentException("Укажите возраст");
            }
            if (age < 0) {
                throw new IllegalArgumentException("Возраст не может быть отрицательным");
            }
            return new User(this);
        }
    }
}
