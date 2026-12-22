package bo.tuki.app.feature.movements.data

import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.RegisterMovementUseCase
import bo.tuki.app.feature.movements.ui.MovementFormViewModel
import bo.tuki.app.feature.movements.ui.MovementsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val movementsModule = module {
    single<MovementsRepository> {
        OfflineFirstMovements(
            movementDao = get(),
            accountDao = get(),
            categoryDao = get(),
            syncCoordinator = get(),
        )
    }
    factory { RegisterMovementUseCase(repository = get()) }
    viewModel { parameters ->
        MovementsViewModel(
            initialAccountId = parameters.getOrNull(),
            listAccounts = get(),
            repository = get(),
        )
    }
    viewModel { (typeName: String) ->
        MovementFormViewModel(
            typeName = typeName,
            listAccounts = get(),
            manageCategories = get(),
            registerMovement = get(),
        )
    }
}
