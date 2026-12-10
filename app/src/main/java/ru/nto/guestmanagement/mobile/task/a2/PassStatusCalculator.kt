
package ru.nto.guestmanagement.mobile.task.a2

import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.model.Scan
import ru.nto.guestmanagement.mobile.model.ScanDirection
import java.time.LocalDateTime

/** A2. Чистая функция определения статуса пропуска. */
fun calculatePassStatus(
    pass: PassDetails,
    scans: List<Scan>,
    now: LocalDateTime
): PassStatus {
    // 1. Отозванный пропуск всегда заблокирован.
    if (pass.revokedAt != null) {
        return PassStatus.BLOCKED
    }

    // 2. Срок действия ещё не начался.
    if (now.isBefore(pass.validFrom)) {
        return PassStatus.NOT_STARTED
    }

    // 3. Срок действия закончился.
    if (now.isAfter(pass.validTo)) {
        return PassStatus.EXPIRED
    }

    // 4. Считаем только входы, совершённые не позднее now.
    val entriesUsed = scans.count { scan ->
        scan.direction == ScanDirection.ENTRY &&
            !scan.scannedAt.isAfter(now)
    }

    if (entriesUsed >= pass.maxEntries) {
        return PassStatus.EXHAUSTED
    }

    // 5. Во всех остальных случаях пропуск активен.
    return PassStatus.ACTIVE
}

