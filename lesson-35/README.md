# Wildcards (Generics)

## Условие и формат

Прочитай два целых. Создай List<Integer>, передай его методу с параметром List<? extends Number> и выведи первый элемент.

## Как подойти к задаче

List<? extends Number> позволяет читать элементы как Number. Добавить туда произвольное число нельзя: фактический тип может быть List<Integer>. В List<? super Integer> можно добавлять Integer, а прочитанное без приведения имеет тип Object.

## Примеры

Кавычки обозначают пробелы у краёв строки. При вводе кавычки не нужны.

### Пример 1

Ввод

    4 9

Вывод

    4

## Тренировочный пример

Прими список разных числовых типов. ? extends Number разрешает передавать список Integer или Double. При чтении элемент известно как минимум Number, у него есть intValue(). Добавлять произвольный Number в такой список нельзя.

Попробуй пример отдельно. Если копируешь его в учебный Main.java, оставь существующую строку package.

    import java.util.List;

    public class Main {
        static int first(List<? extends Number> items) {
            return items.get(0).intValue();
        }

        public static void main(String[] args) {
            System.out.println(first(List.of(7.8, 2.1)));
        }
    }

Вывод

    7

## Самопроверка

Открой src/main/java/kublab/lesson35/Main.java, сохрани решение и запусти TaskTests рядом с ним. Сохрани первую строку package, чтобы IntelliJ различала уроки. Дополнительные классы можно объявить в том же файле без public. Печатай только оговорённый результат. После открытых примеров TaskTests отправит Main.java на проверку KubLab. Если все проверки пройдут, скопируй код зачёта из консоли и вставь его в этот урок KubLab.
