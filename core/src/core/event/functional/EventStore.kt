package com.maksimowiczm.core.event.functional

import com.maksimowiczm.core.event.DomainEvent

interface EventStore : EventSource<DomainEvent>, EventSink<DomainEvent>
