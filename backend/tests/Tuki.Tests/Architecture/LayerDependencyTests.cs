using System.Reflection;
using System.Runtime.CompilerServices;
using NetArchTest.Rules;

namespace Tuki.Tests.Architecture;

/// <summary>
/// Cada servicio es un solo proyecto y la capa de cada clase la decide su espacio de nombres,
/// no su carpeta, así que el compilador no impide que una capa use otra. Estos tests revisan
/// las reglas de backend/AGENTS.md.
/// </summary>
public sealed class LayerDependencyTests
{
    private static readonly string[] Layers = ["Domain", "Application", "Infrastructure", "Api"];

    public static TheoryData<string> Services => new() { "Identity", "Finance" };

    [Theory]
    [MemberData(nameof(Services))]
    public void Domain_depends_on_no_other_layer_nor_framework(string service)
    {
        AssertLayerDoesNotDependOn(
            service,
            "Domain",
            $"Tuki.{service}.Application",
            $"Tuki.{service}.Infrastructure",
            $"Tuki.{service}.Api",
            "Tuki.ServiceDefaults",
            "Microsoft.AspNetCore",
            "Microsoft.EntityFrameworkCore"
        );
    }

    [Theory]
    [MemberData(nameof(Services))]
    public void Application_does_not_depend_on_infrastructure_nor_api(string service)
    {
        AssertLayerDoesNotDependOn(service, "Application", $"Tuki.{service}.Infrastructure", $"Tuki.{service}.Api");
    }

    [Theory]
    [MemberData(nameof(Services))]
    public void Infrastructure_does_not_depend_on_api(string service)
    {
        AssertLayerDoesNotDependOn(service, "Infrastructure", $"Tuki.{service}.Api");
    }

    /// <summary>
    /// Las reglas de arriba se aplican por espacio de nombres. Una clase fuera de las cuatro
    /// capas se saltaría todas: pasa, por ejemplo, si el IDE le pone el nombre de su carpeta
    /// (Tuki.Identity.Controllers) en vez del de su capa (Tuki.Identity.Api).
    /// </summary>
    [Theory]
    [MemberData(nameof(Services))]
    public void Every_type_belongs_to_a_layer(string service)
    {
        var layerNamespaces = Layers.Select(layer => $"Tuki.{service}.{layer}").ToList();

        var outsiders = Assembly
            .Load($"Tuki.{service}")
            .GetTypes()
            .Where(type => !IsGenerated(type))
            .Where(type =>
                !layerNamespaces.Any(layer =>
                    type.Namespace == layer || type.Namespace?.StartsWith(layer + ".", StringComparison.Ordinal) == true
                )
            )
            .Select(type => type.FullName)
            .ToList();

        Assert.True(
            outsiders.Count == 0,
            $"Estos tipos de {service} no están en ninguna capa: {string.Join(", ", outsiders)}. "
                + $"Usa uno de estos espacios de nombres: {string.Join(", ", layerNamespaces)}."
        );
    }

    /// <summary>
    /// Tipos que no escribe una persona: Program, el código que genera el compilador y el que
    /// agregan los generadores de ASP.NET y .NET en sus propios espacios de nombres.
    /// </summary>
    private static bool IsGenerated(Type type) =>
        (type.Namespace is null && type.Name == "Program")
        || type.FullName!.Contains('<') // También los anidados dentro de uno generado.
        || type.IsDefined(typeof(CompilerGeneratedAttribute), inherit: false)
        || type.Namespace?.StartsWith("Microsoft.", StringComparison.Ordinal) == true
        || type.Namespace?.StartsWith("System.", StringComparison.Ordinal) == true;

    private static void AssertLayerDoesNotDependOn(string service, string layer, params string[] forbidden)
    {
        var result = Types
            .InAssembly(Assembly.Load($"Tuki.{service}"))
            .That()
            .ResideInNamespace($"Tuki.{service}.{layer}")
            .ShouldNot()
            .HaveDependencyOnAny(forbidden)
            .GetResult();

        var offenders = result.FailingTypeNames ?? [];
        Assert.True(
            result.IsSuccessful,
            $"{layer} de {service} no puede depender de {string.Join(", ", forbidden)}. "
                + $"Tipos que lo hacen: {string.Join(", ", offenders)}."
        );
    }
}
