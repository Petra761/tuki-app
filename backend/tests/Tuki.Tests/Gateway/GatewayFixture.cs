namespace Tuki.Tests.Gateway;

/// <summary>Gateway con Identity y Finance falsos, compartido por los tests de una clase.</summary>
public sealed class GatewayFixture : IAsyncLifetime
{
    private StubService? _identity;
    private StubService? _finance;

    public GatewayFactory Factory { get; private set; } = null!;
    public string IdentityAddress => _identity!.Address;
    public string FinanceAddress => _finance!.Address;

    public async Task InitializeAsync()
    {
        _identity = await StubService.StartAsync("identity");
        _finance = await StubService.StartAsync("finance");
        Factory = new GatewayFactory(IdentityAddress, FinanceAddress);
    }

    public async Task DisposeAsync()
    {
        await Factory.DisposeAsync();
        if (_identity is not null)
            await _identity.DisposeAsync();
        if (_finance is not null)
            await _finance.DisposeAsync();
    }
}
