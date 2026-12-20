namespace Tuki.Finance.Domain;

public enum MovementType
{
    /// <summary>Gasto.</summary>
    Expense,

    /// <summary>Ingreso.</summary>
    Income,
}

/// <summary>Código de cada tipo en la API y en la base de datos. No se renombran.</summary>
public static class MovementTypeCodes
{
    public const string Expense = "expense";
    public const string Income = "income";

    public static string ToCode(this MovementType type) =>
        type switch
        {
            MovementType.Expense => Expense,
            MovementType.Income => Income,
            _ => throw new ArgumentOutOfRangeException(nameof(type), type, "Tipo de movimiento sin código."),
        };

    public static MovementType FromCode(string code) =>
        code switch
        {
            Expense => MovementType.Expense,
            Income => MovementType.Income,
            _ => throw new ArgumentOutOfRangeException(nameof(code), code, "Código de tipo de movimiento desconocido."),
        };
}
