# Refactor

## Problem
In the initial version, every service kept its own copy of the messaging code: the event records (`AlertTriggeredEvent` had 3 copies; `RuleChangedEvent`, `RuleDeletedEvent` and `PriceUpdatedEvent` had 2 each), 3 identical copies of `BaseMessageListener`, and the exchange name and routing keys typed out in every `RabbitConfig`.
The services only understand each other if these copies stay identical, which causes broken code if something is changed in one class and not the other.
This violated the DRY principle.

## Solution
All shared messaging code was moved into a new library module, `messaging-contracts` with the event records, the exchange and routing-key constants, `BaseMessageListener`, and the shared exchange and JSON converter setup.
Each service now depends on this module, and its own `RabbitConfig` now declares only that service's queues and bindings.

## Benefit
- Each event is defined once, so a mismatch between services is a compile error instead of an error at runtime.
- Changing an event or routing key is one code edit instead of three or four.
- One `BaseMessageListener` now defines the steps for the listeners in three services.