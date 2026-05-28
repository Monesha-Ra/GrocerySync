import { S } from "./GlobalStyle";

export const SectionHeader = ({ label }: { label: string }) => {

  return <p style={S.sectionTitle}>{label}</p>;

}