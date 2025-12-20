import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/login/src/vaadin-login-form.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import 'Frontend/generated/jar-resources/vaadin-grid-flow-selection-column.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/buttonFunctions.js';
import '@vaadin/form-layout/src/vaadin-form-layout.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/contextMenuConnector.js';
import 'Frontend/generated/jar-resources/contextMenuTargetConnector.js';
import '@vaadin/form-layout/src/vaadin-form-item.js';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/gridConnector.ts';
import '@vaadin/number-field/src/vaadin-number-field.js';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/app-layout/src/vaadin-drawer-toggle.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/notification/src/vaadin-notification.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import '@vaadin/vaadin-lumo-styles/color-global.js';
import '@vaadin/vaadin-lumo-styles/typography-global.js';
import '@vaadin/vaadin-lumo-styles/sizing.js';
import '@vaadin/vaadin-lumo-styles/spacing.js';
import '@vaadin/vaadin-lumo-styles/style.js';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === '347f84d11e618d3c02a9025b0ce2f8c97cdc5930c3b36453c71bd7b9b5b25742') {
    pending.push(import('./chunks/chunk-26275b93afd50764807baca105a24b07df82777c25f3909b3fa711f3bc2890f9.js'));
  }
  if (key === '2fa608eddaf0f66c3c705b4366d310fb104cb93cd08147914ded2f9f7ac52fed') {
    pending.push(import('./chunks/chunk-3d12bea1d4f53be300d2294495b10f59411d04d916f1e9e2d836c3e082a86587.js'));
  }
  if (key === 'e7d15a5b45f7c1fd87a70fbcff680e84e1d6f8ebc8d9f5c0a7f4a09d3efe0097') {
    pending.push(import('./chunks/chunk-be3ede42b0718fef47542e111730c24ab00bb4c137a084da7ed90f17a6838d6c.js'));
  }
  if (key === '3e73bb00e8d2e87593af05f88805d2d938613b60b31a3b82a84cc0f03115f64b') {
    pending.push(import('./chunks/chunk-e11d66ec754150874a2151c519a626f53411d7f0e081890b114b374169a0c15e.js'));
  }
  if (key === 'c13a515c4e516b7fc718bb7d720622a398a9b183295632540fc5309753a87686') {
    pending.push(import('./chunks/chunk-be3ede42b0718fef47542e111730c24ab00bb4c137a084da7ed90f17a6838d6c.js'));
  }
  if (key === '711520f9c71a18514c369d6e58232d9f0d483d4beee016ace56388fa9577aba1') {
    pending.push(import('./chunks/chunk-dda318486249ab2d9d936392a2c1057ae88823b22983d02d46ea36938a079f0e.js'));
  }
  return Promise.all(pending);
}

window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}