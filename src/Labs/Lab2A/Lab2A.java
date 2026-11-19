package Labs.Lab2A;

/*
Генерички типови и функционални интерфејси


Потребно е да имплементирате едноставен систем за валидација на податоци, користејќи генерички типови, функционални интерфејси и ламбда изрази.

Валидатор проверува дали одредена вредност исполнува зададен услов. Резултатот од проверката покажува дали вредноста е валидна и, доколку не е, содржи пораки за грешки. Валидаторите треба да може да се комбинираат за да се проверат повеќе услови.
1. Класа Labs.Lab2A.ValidationResult

Имплементирајте непроменлива (immutable) класа која го претставува резултатот од валидацијата и ги чува пораките за грешки.

Потребни методи:

    public static Labs.Lab2A.ValidationResult ok() – враќа успешен резултат без грешки.
    public static Labs.Lab2A.ValidationResult error(String message) – враќа резултат со една грешка. Ако message е null или празен стринг, фрла IllegalArgumentException.
    public static Labs.Lab2A.ValidationResult of(List<String> errors) – враќа резултат со зададените грешки. Празна листа означува успешна валидација. Ако errors е null, фрла IllegalArgumentException.
    public boolean isValid() – враќа true ако нема грешки, инаку false.
    public List<String> getErrors() – ги враќа грешките по редоследот на нивното додавање; за успешен резултат враќа празна листа.

Методот of мора да направи копија од добиената листа, така што подоцнежните промени на оригиналната листа нема да влијаат на резултатот. Листата вратена од getErrors() не смее да се менува: обид за промена треба да фрли UnsupportedOperationException.
2. Интерфејс Labs.Lab2A.Validator<T>

Дефинирајте генерички функционален интерфејс Labs.Lab2A.Validator<T>, означен со @FunctionalInterface, со еден апстрактен метод:

Labs.Lab2A.ValidationResult validate(T value);

Интерфејсот треба да ги содржи и следните методи:
default Labs.Lab2A.Validator<T> and(Labs.Lab2A.Validator<? super T> other)

Враќа нов валидатор кој последователно применува два валидатори врз истата вредност:

    Прво се извршува тековниот валидатор.
    Ако првата проверка е неуспешна, веднаш се враќа нејзиниот резултат, без да се повика other.
    Ако првата проверка е успешна, се извршува other и се враќа неговиот резултат.

Ако other е null, се фрла IllegalArgumentException.
static <T> Labs.Lab2A.Validator<T> notNull()

Враќа валидатор кој при null вредност ја враќа грешката must not be null. За секоја друга вредност враќа успешен резултат.
static Labs.Lab2A.Validator<String> minLength(int min)

Враќа валидатор кој проверува дали стрингот има најмалку min карактери.

    Ако вредноста е null: must not be null.
    Ако стрингот е пократок од min: must have at least <min> characters (заменете го <min> со зададениот број).
    Инаку, валидацијата е успешна.
    Ако min < 0, се фрла IllegalArgumentException при креирање на валидаторот.

static Labs.Lab2A.Validator<Integer> range(int min, int max)

Враќа валидатор кој проверува дали бројот е во интервалот од min до max, вклучувајќи ги границите.

    Ако вредноста е null: must not be null.
    Ако бројот е надвор од интервалот: must be between <min> and <max> (заменете ги ознаките со зададените граници).
    Инаку, валидацијата е успешна.
    Ако min > max, се фрла IllegalArgumentException при креирање на валидаторот.

3. Класа Labs.Lab2A.User

Имплементирајте класа Labs.Lab2A.User со атрибути:

    String name
    Integer age
    String email

Класата треба да има конструктор:

public Labs.Lab2A.User(String name, Integer age, String email)

и методи getName(), getAge() и getEmail().

Сите атрибути може да имаат вредност null. Не вршете валидација во конструкторот: за тоа ќе биде задолжена класата Labs.Lab2A.UserValidation.
4. Класа Labs.Lab2A.UserValidation

Имплементирајте класа Labs.Lab2A.UserValidation со статички метод:

public static Labs.Lab2A.ValidationResult validate(Labs.Lab2A.User user)

Методот треба да ги валидира трите атрибути на корисникот според следните правила, по наведениот редослед:

    name – прво проверете дали не е null, а потоа дали има најмалку 3 карактери.
    age – прво проверете дали не е null, а потоа дали вредноста е во интервалот 18–120 (вклучително).
    email – прво проверете дали не е null, потоа дали има најмалку 5 карактери и на крај дали го содржи знакот @. Последната проверка треба да биде дефинирана со ламбда израз и, ако не е исполнета, да ја врати грешката must contain @.

Напомена:

    За секој атрибут користете ги соодветните валидатори од Labs.Lab2A.Validator<T> и комбинирајте ги со методот and. Со тоа за еден атрибут ќе се пријави само првата грешка: на пример, ако email има само два карактера и нема @, треба да се пријави грешката за должината, а не и грешката за @.
    Проверете ги сите три атрибути, дури и кога некој од нив е невалиден. Соберете ги грешките по редослед name, age, email.
    Пред секоја грешка додадете го името на атрибутот и :, на пример name: must not be null или email: must contain @.
    Ако сите атрибути се валидни, вратете успешен резултат без грешки.
    Ако аргументот user е null, фрлете IllegalArgumentException.

Пример за користење

Labs.Lab2A.Validator<String> name = Labs.Lab2A.Validator.<String>notNull()
        .and(Labs.Lab2A.Validator.minLength(3));

System.out.println(name.validate("Ana").isValid());
System.out.println(name.validate("Al").getErrors());
System.out.println(name.validate(null).getErrors());

Labs.Lab2A.Validator<Integer> age = Labs.Lab2A.Validator.range(18, 120);
System.out.println(age.validate(17).getErrors());

Labs.Lab2A.ValidationResult result = Labs.Lab2A.UserValidation.validate(
        new Labs.Lab2A.User("Al", 17, "al")
);

System.out.println(result.isValid());
System.out.println(result.getErrors());

Очекуван излез:

true
[must have at least 3 characters]
[must not be null]
[must be between 18 and 120]
false
[name: must have at least 3 characters, age: must be between 18 and 120, email: must have at least 5 characters]

Generics and Functional Interfaces (Home)


Implement a simple data validation system using generics, functional interfaces, and lambda expressions.

A validator checks whether a value satisfies a particular condition. The validation result indicates whether the value is valid and, if it is not, contains error messages. Validators should be combinable to check multiple conditions.

In Part B, during the laboratory session, you will extend your Part A implementation.
1. Class Labs.Lab2A.ValidationResult

Implement an immutable class representing a validation result and storing its error messages.

Required methods:

    public static Labs.Lab2A.ValidationResult ok() – returns a successful result with no errors.
    public static Labs.Lab2A.ValidationResult error(String message) – returns a result containing one error. If message is null or an empty string, throw IllegalArgumentException.
    public static Labs.Lab2A.ValidationResult of(List<String> errors) – returns a result containing the specified errors. An empty list means successful validation. If errors is null, throw IllegalArgumentException.
    public boolean isValid() – returns true if there are no errors, otherwise false.
    public List<String> getErrors() – returns the errors in the order they were added; returns an empty list for successful validation.

Immutability: The of method must copy the supplied list so that later changes to the original list do not affect the result. The list returned by getErrors() must be unmodifiable: attempting to modify it must throw UnsupportedOperationException.
2. Interface Labs.Lab2A.Validator<T>

Define a generic functional interface Labs.Lab2A.Validator<T>, annotated with @FunctionalInterface, with one abstract method:

Labs.Lab2A.ValidationResult validate(T value);

The interface must also provide the following methods:
default Labs.Lab2A.Validator<T> and(Labs.Lab2A.Validator<? super T> other)

Returns a new validator that applies two validators to the same value in sequence:

    First, execute the current validator.
    If the first validation fails, return its result immediately without calling other.
    If the first validation succeeds, execute other and return its result.

If other is null, throw IllegalArgumentException.
static <T> Labs.Lab2A.Validator<T> notNull()

Returns a validator that produces the error must not be null for a null value. Any non-null value is valid.
static Labs.Lab2A.Validator<String> minLength(int min)

Returns a validator that checks whether a string has at least min characters.

    If the value is null: must not be null.
    If the string is shorter than min: must have at least <min> characters (replace <min> with the actual minimum).
    Otherwise, validation succeeds.
    If min < 0, throw IllegalArgumentException when the validator is created.

static Labs.Lab2A.Validator<Integer> range(int min, int max)

Returns a validator that checks whether an integer is between min and max, including both bounds.

    If the value is null: must not be null.
    If it is outside the interval: must be between <min> and <max> (replace the placeholders with the actual bounds).
    Otherwise, validation succeeds.
    If min > max, throw IllegalArgumentException when the validator is created.

3. Class Labs.Lab2A.User

Implement a Labs.Lab2A.User class with these fields:

    String name
    Integer age
    String email

Provide the constructor:

public Labs.Lab2A.User(String name, Integer age, String email)

and the methods getName(), getAge(), and getEmail().

All fields may contain null values. Do not validate values in the constructor: the Labs.Lab2A.UserValidation class will handle validation.
4. Class Labs.Lab2A.UserValidation

Implement a Labs.Lab2A.UserValidation class with the following static method:

public static Labs.Lab2A.ValidationResult validate(Labs.Lab2A.User user)

The method must validate the user's three fields according to the following rules, in the specified order:

    name – first check that it is not null, then that it contains at least 3 characters.
    age – first check that it is not null, then that it is between 18 and 120 (inclusive).
    email – first check that it is not null, then that it contains at least 5 characters, and finally that it contains the @ character. Define the last check using a lambda expression; when it fails, return the error must contain @.

Note:

    Use the appropriate validators from Labs.Lab2A.Validator<T> for each field and combine them with and. This ensures that only the first error for each field is reported. For example, if email has only two characters and does not contain @, report the length error, not the @ error as well.
    Validate all three fields, even if an earlier field is invalid. Collect their errors in the order name, age, email.
    Prefix every error with the field name followed by :, for example name: must not be null or email: must contain @.
    If all fields are valid, return a successful result without errors.
    If user is null, throw IllegalArgumentException.

Usage Example

Labs.Lab2A.Validator<String> name = Labs.Lab2A.Validator.<String>notNull()
        .and(Labs.Lab2A.Validator.minLength(3));

System.out.println(name.validate("Ana").isValid());
System.out.println(name.validate("Al").getErrors());
System.out.println(name.validate(null).getErrors());

Labs.Lab2A.Validator<Integer> age = Labs.Lab2A.Validator.range(18, 120);
System.out.println(age.validate(17).getErrors());

Labs.Lab2A.ValidationResult result = Labs.Lab2A.UserValidation.validate(
        new Labs.Lab2A.User("Al", 17, "al")
);

System.out.println(result.isValid());
System.out.println(result.getErrors());

Expected output:

true
[must have at least 3 characters]
[must not be null]
[must be between 18 and 120]
false
[name: must have at least 3 characters, age: must be between 18 and 120, email: must have at least 5 characters]

*/

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

// ===================== Part A: your classes =====================
//
// Write Labs.Lab2A.ValidationResult, Labs.Lab2A.Validator, Labs.Lab2A.User and Labs.Lab2A.UserValidation here.

/*
TODO: your Part A code here
*/

final class ValidationResult{
    private final List<String> porakiZaGreski;

    private ValidationResult(List<String> porakiZaGreski) { // prima lista od greski
        this.porakiZaGreski = List.copyOf(porakiZaGreski); // praime kopija radi immutability
    }
    public static ValidationResult ok(){
        return new ValidationResult(List.of()); // empty list
    }
    public static ValidationResult error(String message){
        if(message == null || message.isEmpty()) throw new IllegalArgumentException();
        return new ValidationResult(List.of(message)); // list with 1 error message
    }
    public static ValidationResult of(List<String> errors){
        if(errors == null) throw new IllegalArgumentException();
        return new ValidationResult(errors); // list with many errors
    }
    public boolean isValid(){
        return porakiZaGreski.isEmpty(); // valid is true if empty
    }
    public List<String> getErrors(){
        return porakiZaGreski; // returns all the errors
    }
}


@FunctionalInterface
interface Validator<T>{
    ValidationResult validate(T value);

    default Validator<T> and(Validator<? super T> other){
        if(other == null) throw new IllegalArgumentException();

        return val -> {
            ValidationResult res = validate(val);
            if(!res.isValid()){
                return res;
            }

            return other.validate(val);
        };
    }

    static <T> Validator<T> notNull(){
        return val -> {
            if(val == null) return ValidationResult.error("must not be null");
            return ValidationResult.ok();
        };
    }

    static Validator<String> minLength(int min){
        if(min < 0) throw new IllegalArgumentException();

        return val -> {
            if(val == null) return ValidationResult.error("must not be null");
            if(val.length() < min) return ValidationResult.error("must have at least "+min+" characters");
            return ValidationResult.ok();
        };
    }

    static Validator<Integer> range(int min, int max){
        if(min>max) throw new IllegalArgumentException();

        return val -> {
            if(val == null) return ValidationResult.error("must not be null");
            if(val < min || val > max) return ValidationResult.error("must be between "+min+" and "+max);
            return ValidationResult.ok();
        };
    }


    // KvizB
//            static <T, V> Validator<T> field(String name, Function<T, V> getter, Validator<V> validator) {
//                if (name == null || getter == null || validator == null) throw new IllegalArgumentException();
//                return t -> {
//
//                    ValidationResult r = validator.validate(getter.apply(t));
//                    if (r.isValid()) return ValidationResult.ok();
//
//                    List<String> greski = new ArrayList<>();
//                    for (String err : r.getErrors()) greski.add(name + ": " + err);
//
//                    return ValidationResult.of(greski);
//                };
//            }
//
//            static <T> Validator<T> allOf(List<Validator<T>> validators) {
//                if (validators == null) throw new IllegalArgumentException();
//                for (Validator<T> v : validators) if (v == null) throw new IllegalArgumentException();
//
//                return t -> {
//                    List<String> greski = new ArrayList<>();
//                    for (Validator<T> v : validators) {
//                        ValidationResult r = v.validate(t);
//                        if (!r.isValid()) greski.addAll(r.getErrors());
//                    }
//                    return greski.isEmpty() ? ValidationResult.ok() : ValidationResult.of(greski);
//                };
//            }
}

class User{
    private String name;
    private Integer age;
    private String email;

    public User(String name, Integer age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    public String getEmail() {
        return email;
    }
}

//class UserValidation{
//    private static final Validator<String> nameValidation = Validator.<String>notNull().and(Validator.minLength(3));
//    private static final Validator<Integer> ageValidation = Validator.<Integer>notNull().and(Validator.range(18,120));
//    private static final Validator<String> emailValidation = Validator.<String>notNull().and(Validator.minLength(5)).and(email -> !email.contains("@") ? ValidationResult.error("must contain @") : ValidationResult.ok());
//
//    public static ValidationResult validate(User user){
//        if(user == null) throw new IllegalArgumentException();
//
//        List<String> greshki = new ArrayList<>();
//
//        ValidationResult nameValidationResult = nameValidation.validate(user.getName());
//        if(!nameValidationResult.isValid()){     // ako ima greski
//            for(String err : nameValidationResult.getErrors()){
//                greshki.add("name: " + err);
//            }
//        }
//
//        ValidationResult ageValidationResult = ageValidation.validate(user.getAge());
//        if(!ageValidationResult.isValid()){
//            for(String err : ageValidationResult.getErrors()){
//                greshki.add("age: " + err);
//            }
//        }
//
//        ValidationResult emailValidationResult = emailValidation.validate(user.getEmail());
//        if(!emailValidationResult.isValid()){
//            for(String err : emailValidationResult.getErrors()){
//                greshki.add("email: " + err);
//            }
//        }
//
//        if(greshki.isEmpty()) return ValidationResult.ok();
//        else return ValidationResult.of(greshki);
//
//    }
//}


class UserValidation {
    private static final Validator<String> nameValidation = Validator.<String>notNull().and(Validator.minLength(3));
    private static final Validator<Integer> ageValidation = Validator.<Integer>notNull().and(Validator.range(18,120));
    private static final Validator<String> emailValidation = Validator.<String>notNull().and(Validator.minLength(5)).and(email -> !email.contains("@") ? ValidationResult.error("must contain @") : ValidationResult.ok());

    public static ValidationResult validate(User user){
        if(user == null) throw new IllegalArgumentException();

        List<String> greshki = new ArrayList<>();

        ValidationResult nameValidationResult = nameValidation.validate(user.getName());
        if(!nameValidationResult.isValid()){     // ako ima greski
            for(String err : nameValidationResult.getErrors()){
                greshki.add("name: " + err);
            }
        }

        ValidationResult ageValidationResult = ageValidation.validate(user.getAge());
        if(!ageValidationResult.isValid()){
            for(String err : ageValidationResult.getErrors()){
                greshki.add("age: " + err);
            }
        }

        ValidationResult emailValidationResult = emailValidation.validate(user.getEmail());
        if(!emailValidationResult.isValid()){
            for(String err : emailValidationResult.getErrors()){
                greshki.add("email: " + err);
            }
        }

        if(greshki.isEmpty()) return ValidationResult.ok();
        else return ValidationResult.of(greshki);

    }
// kvizB
//    public static ValidationResult userValidate(User user) {
//        if (user == null) throw new IllegalArgumentException();
//
//        List<Validator<User>> validators = new ArrayList<>();
//
//        validators.add( Validator.field("name", User::getName, nameValidation) );
//        validators.add( Validator.field("age", User::getAge, ageValidation) );
//        validators.add( Validator.field("email", User::getEmail, emailValidation ) );
//
//        return Validator.allOf(validators).validate(user);
//    }


}


// ===================== Test harness (do not modify) =====================
//
// Reads commands from standard input (one per line) and calls your classes.
// Validators have a name (e.g. V) and a type: STR (Labs.Lab2A.Validator<String>) or INT (Labs.Lab2A.Validator<Integer>).
// NULL means null. Values must not contain spaces.

//public
class Lab2 {
    private static final Map<String, Validator<?>> vals = new HashMap<>();
    private static final Map<String, String> types = new HashMap<>();

    private static String show(ValidationResult r) {
        return r.isValid() ? "Valid" : "Invalid: " + r.getErrors();
    }

    private static boolean missing(String name) {
        if (!vals.containsKey(name)) {
            System.out.println("No validator " + name);
            return true;
        }
        return false;
    }

    private static Validator<String> strAtom(String tok) {
        if (tok.equals("NOTNULL")) return Validator.<String>notNull();
        if (tok.startsWith("MINLEN:")) return Validator.minLength(Integer.parseInt(tok.substring(7)));
        if (tok.equals("HASAT")) {
            return s -> s.contains("@") ? ValidationResult.ok() : ValidationResult.error("must contain @");
        }
        throw new IllegalStateException("unknown atom " + tok);
    }

    private static Validator<Integer> intAtom(String tok) {
        if (tok.equals("NOTNULL")) return Validator.<Integer>notNull();
        if (tok.startsWith("RANGE:")) {
            String[] r = tok.split(":");
            return Validator.range(Integer.parseInt(r[1]), Integer.parseInt(r[2]));
        }
        throw new IllegalStateException("unknown atom " + tok);
    }

    private static String strValue(String t) {
        return t.equals("NULL") ? null : t;
    }

    private static Integer intValue(String t) {
        return t.equals("NULL") ? null : Integer.valueOf(t);
    }

    private static List<String> errorList(String t) {
        List<String> list = new ArrayList<>();
        if (!t.equals("-")) list.addAll(Arrays.asList(t.split(",")));
        return list;
    }

    @SuppressWarnings("unchecked")
    private static void run(String[] p) {
        switch (p[0]) {
            //   VAL <name> <STR|INT> <expr>   a chain of atoms joined with '>' (= .and(next))
            //        STR atoms: NOTNULL, MINLEN:<n>, HASAT (a lambda: "must contain @"), OBJNOTNULL (Labs.Lab2A.Validator<Object>.notNull())
            //        INT atoms: NOTNULL, RANGE:<min>:<max>
            case "VAL": {
                String[] toks = p[3].split(">");
                if (p[2].equals("STR")) {
                    Validator<String> v = null;
                    for (String tok : toks) {
                        if (tok.equals("OBJNOTNULL")) {
                            v = v.and(Validator.<Object>notNull());          // Labs.Lab2A.Validator<Object> where Labs.Lab2A.Validator<? super String> is expected
                        } else {
                            Validator<String> next = strAtom(tok);
                            v = (v == null) ? next : v.and(next);
                        }
                    }
                    vals.put(p[1], v);
                } else {
                    Validator<Integer> v = null;
                    for (String tok : toks) {
                        Validator<Integer> next = intAtom(tok);
                        v = (v == null) ? next : v.and(next);
                    }
                    vals.put(p[1], v);
                }
                types.put(p[1], p[2]);
                System.out.println("Defined " + p[1] + " (" + p[2] + ")");
                break;
            }
            case "CHECK": {
                if (missing(p[1])) break;
                ValidationResult r = types.get(p[1]).equals("STR")
                        ? ((Validator<String>) vals.get(p[1])).validate(strValue(p[2]))
                        : ((Validator<Integer>) vals.get(p[1])).validate(intValue(p[2]));
                System.out.println(show(r));
                break;
            }
            case "AND_NULL":
                if (missing(p[1])) break;
                ((Validator<String>) vals.get(p[1])).and(null);
                System.out.println("No exception");
                break;
            case "MODIFY": {
                if (missing(p[1])) break;
                ValidationResult r = types.get(p[1]).equals("STR")
                        ? ((Validator<String>) vals.get(p[1])).validate(strValue(p[2]))
                        : ((Validator<Integer>) vals.get(p[1])).validate(intValue(p[2]));
                r.getErrors().add("x");
                System.out.println("Modified");
                break;
            }
            case "RESULT_OK":
                System.out.println("ok: " + show(ValidationResult.ok()));
                break;
            case "RESULT_OK_MODIFY":
                ValidationResult.ok().getErrors().add("x");
                System.out.println("Modified");
                break;
            case "RESULT_ERROR":
                System.out.println("error: " + show(ValidationResult.error(p[1].equals("NULL") ? null : p[1].equals("EMPTY") ? "" : p[1])));
                break;
            case "RESULT_ERROR_MODIFY":
                ValidationResult.error(p[1]).getErrors().add("x");
                System.out.println("Modified");
                break;
            case "RESULT_OF":
                System.out.println("of: " + show(ValidationResult.of(errorList(p[1]))));
                break;
            case "RESULT_OF_COPY": {
                List<String> src = errorList(p[1]);
                ValidationResult r = ValidationResult.of(src);
                src.add("late");
                if (src.size() > 1) src.set(0, "changed");
                System.out.println("after change: " + show(r));
                break;
            }
            case "RESULT_OF_MODIFY":
                ValidationResult.of(errorList(p[1])).getErrors().add("x");
                System.out.println("Modified");
                break;
            case "RESULT_OF_NULL":
                ValidationResult.of(null);
                System.out.println("No exception");
                break;
            case "USER":
                System.out.println(show(UserValidation.validate(new User(strValue(p[1]), intValue(p[2]), strValue(p[3])))));
                break;
            case "USER_NULL":
                UserValidation.validate(null);
                System.out.println("No exception");
                break;
            default:
                System.out.println("Unknown command");
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            if (p[0].equals("END")) break;
            try {
                run(p);
            } catch (IllegalArgumentException e) {
                System.out.println("IllegalArgumentException");
            } catch (UnsupportedOperationException e) {
                System.out.println("UnsupportedOperationException");
            }
        }
    }
}