import React, { useEffect, useRef } from 'react';
import { act, render, waitFor } from '@testing-library/react-native';
import { Text } from 'react-native';
import { FittedSheet, type FittedSheetRef } from '../index';

const ShownSheet = ({ onSheetBackPress }: { onSheetBackPress?: () => void }) => {
  const sheetRef = useRef<FittedSheetRef>(null);
  useEffect(() => {
    sheetRef.current?.show();
  }, []);
  return (
    <FittedSheet ref={sheetRef} onSheetBackPress={onSheetBackPress}>
      <Text>Sheet Content</Text>
    </FittedSheet>
  );
};

const renderShown = async (onSheetBackPress?: () => void) => {
  const screen = render(<ShownSheet onSheetBackPress={onSheetBackPress} />);
  await waitFor(() => expect(screen.getByText('Sheet Content')).toBeTruthy());
  return screen;
};

const nativeSheet = (screen: ReturnType<typeof render>) =>
  screen.UNSAFE_root.findByType('SheetView' as any);

describe('FittedSheet back press', () => {
  it('leaves back to the native dismissal when no handler is set', async () => {
    const screen = await renderShown();

    expect(nativeSheet(screen).props.interceptsBackPress).toBe(false);
  });

  it('asks native to intercept back and calls the handler on the event', async () => {
    const onSheetBackPress = jest.fn();
    const screen = await renderShown(onSheetBackPress);

    expect(nativeSheet(screen).props.interceptsBackPress).toBe(true);
    act(() => nativeSheet(screen).props.onSheetBackPress());
    expect(onSheetBackPress).toHaveBeenCalledTimes(1);
  });

  it('stops intercepting when the handler is removed', async () => {
    const screen = await renderShown(jest.fn());

    screen.rerender(<ShownSheet />);

    expect(nativeSheet(screen).props.interceptsBackPress).toBe(false);
  });
});
