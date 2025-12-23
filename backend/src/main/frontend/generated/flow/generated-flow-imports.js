import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/buttonFunctions.js';
import '@vaadin/login/src/vaadin-login-form.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import '@vaadin/side-nav/src/vaadin-side-nav.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/progress-bar/src/vaadin-progress-bar.js';
import '@vaadin/icon/src/vaadin-icon.js';
import '@vaadin/side-nav/src/vaadin-side-nav-item.js';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/icons/vaadin-iconset.js';
import '@vaadin/app-layout/src/vaadin-drawer-toggle.js';
import '@vaadin/scroller/src/vaadin-scroller.js';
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
    pending.push(import('./chunks/chunk-8fb8633ddb97780f9beb2090a174dee8ee8e78a38e63850531135140c1de6d72.js'));
  }
  if (key === '2fa608eddaf0f66c3c705b4366d310fb104cb93cd08147914ded2f9f7ac52fed') {
    pending.push(import('./chunks/chunk-0d3a7abd182fc0fa3c345d66401737d66f8f6ac55a023e70a98fb60c05d01d49.js'));
  }
  if (key === '3e73bb00e8d2e87593af05f88805d2d938613b60b31a3b82a84cc0f03115f64b') {
    pending.push(import('./chunks/chunk-dc327d5c1511c0a43553e6c20a44a9d340351530046f9e72e3ba7181e413bd92.js'));
  }
  if (key === '711520f9c71a18514c369d6e58232d9f0d483d4beee016ace56388fa9577aba1') {
    pending.push(import('./chunks/chunk-05f0aef6c9fc6e9307e57410dcdb43e3abf243f6dc7b9cf38e2473d4917d4ea0.js'));
  }
  if (key === '7a84900e666867203faa947c93da4d5087a9f6dcfc43a8008105f6236fab8892') {
    pending.push(import('./chunks/chunk-ea4891886576e65805914857219adbc53d1a847e532c21c8c797e3155318b24b.js'));
  }
  if (key === 'e7d15a5b45f7c1fd87a70fbcff680e84e1d6f8ebc8d9f5c0a7f4a09d3efe0097') {
    pending.push(import('./chunks/chunk-a99dc8cc6aaad4053e8b0a20649c41f9d2196da184b3673ec6122c46d85d4f94.js'));
  }
  if (key === 'c13a515c4e516b7fc718bb7d720622a398a9b183295632540fc5309753a87686') {
    pending.push(import('./chunks/chunk-126f2add39a9dea6497b206326c454bfe38214d4c0f59c520587c602e95e5708.js'));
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