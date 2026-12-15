namespace Tuki.Finance.Domain;

/// <summary>Tipo de cuenta, en el orden en que la app muestra las secciones.</summary>
public enum AccountKind
{
    Cash,
    Card,
    DigitalWallet,
    Person,
}

/// <summary>Código de cada tipo en la API y en la base de datos. No se renombran.</summary>
public static class AccountKindCodes
{
    public const string Cash = "cash";
    public const string Card = "card";
    public const string DigitalWallet = "digital_wallet";
    public const string Person = "person";

    public static string ToCode(this AccountKind kind) =>
        kind switch
        {
            AccountKind.Cash => Cash,
            AccountKind.Card => Card,
            AccountKind.DigitalWallet => DigitalWallet,
            AccountKind.Person => Person,
            _ => throw new ArgumentOutOfRangeException(nameof(kind), kind, "Tipo de cuenta sin código."),
        };

    public static AccountKind FromCode(string code) =>
        code switch
        {
            Cash => AccountKind.Cash,
            Card => AccountKind.Card,
            DigitalWallet => AccountKind.DigitalWallet,
            Person => AccountKind.Person,
            _ => throw new ArgumentOutOfRangeException(nameof(code), code, "Código de tipo de cuenta desconocido."),
        };
}
