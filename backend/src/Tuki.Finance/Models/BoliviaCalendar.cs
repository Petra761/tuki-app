namespace Tuki.Finance.Domain;

/// <summary>
/// "Hoy" y "este mes" son los de Bolivia (UTC−4, sin horario de verano), no los del servidor:
/// a las 21:00 en Bolivia ya es mañana en UTC.
/// </summary>
public static class BoliviaCalendar
{
    private static readonly TimeSpan Offset = TimeSpan.FromHours(-4);

    public static DateOnly Today(DateTimeOffset now) => DateOnly.FromDateTime(now.ToOffset(Offset).DateTime);

    public static DateOnly FirstDayOfMonth(DateTimeOffset now)
    {
        var today = Today(now);
        return new DateOnly(today.Year, today.Month, 1);
    }
}
