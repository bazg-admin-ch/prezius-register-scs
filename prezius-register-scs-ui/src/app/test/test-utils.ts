import * as path from 'path';
import { QdMenuButtonActionConfig } from '@quadrel-enterprise-ui/framework';

export function readJsonFile(fileName: string): any {
  const mockResponsePath = path.join(__dirname, '../../../../prezius-register-scs-web/src/test/resources/rest-bodies/' + fileName);
  return JSON.parse(JSON.stringify(require(mockResponsePath)));
  // is needed to return a copy of the json, to prevent unwanted modifications of the file itself
}

export function findCustomActionByI18nLabel(customActions: QdMenuButtonActionConfig[], i18nLabel: string): QdMenuButtonActionConfig {
  const action = customActions.find((customAction) => customAction.label?.i18n === i18nLabel);
  if (!action) {
    throw new Error(`No custom action found with i18n label "${i18nLabel}"`);
  }
  return action;
}
