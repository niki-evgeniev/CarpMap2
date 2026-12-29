package nevg.carpmap2.Utility;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class ReservoirApiCatalog {
    private ReservoirApiCatalog() {}

    // Keep in sync with ReservoirAPI's PdfReaderServiceImpl.nameOfReservoir.
    private static final Map<String, String> API_NAMES = Set.of(
            "Искър", "Бели Искър", "Среченска бара", "Христо Смирненски",
            "Йовковци", "Тича", "Камчия", "Ясна поляна",
            "Асеновец", "Боровица", "Студена", "Дяково",
            "Порой", "Ахелой", "Панчарево", "Ястребино",
            "Кула", "Рабиша", "Огоста", "Сопот",
            "Горни Дъбник", "Бели Лом", "Съединение", "Георги Трайков(Цонево)",
            "Жребчево", "Малко Шарково", "Домлян", "Пясъчник",
            "Тополница", "Тракиец", "Пчелина", "Александър Стамболийски",
            "Копринка", "Белмекен-Чаира", "Белмекен", "Чаира",
            "Голям Беглик-Широка поляна", "Широка поляна", "Беглика", "Голям Беглик",
            "Тошков Чарк", "Батак", "Доспат", "Цанков камък",
            "Въча", "Кричим", "Кърджали", "Студен кладенец",
            "Ивайловград"
    ).stream().collect(Collectors.toUnmodifiableMap(name -> name.toLowerCase(Locale.ROOT), Function.identity()));

    public static Optional<String> findName(String name) {
        if (name == null) return Optional.empty();
        return Optional.ofNullable(API_NAMES.get(name.strip().toLowerCase(Locale.ROOT)));
    }
}
